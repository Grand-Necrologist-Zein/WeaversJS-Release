# This Source Code Form is subject to the terms of the Mozilla Public
# License, v. 2.0. If a copy of the MPL was not distributed with this
# file, You can obtain one at https://mozilla.org/MPL/2.0/.

"""Offline Java 17 production-SRG build. Compile against separately obtained, hash-pinned dependencies."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import tomllib
import zipfile

PROJECT=Path(__file__).resolve().parent

def digest(p):
    with p.open("rb") as f:return hashlib.file_digest(f,"sha256").hexdigest()

def build(mods, libraries, game, output=None):
    """Pin each compilation input and zip only original class files and declared resources."""
    pins=json.loads((PROJECT/"dependency-pins.json").read_text())
    inputs={game:pins["srg"]["sha256"]}
    inputs.update({mods/name:sha for name,sha in pins["mods"].items()})
    inputs.update({libraries/name:sha for name,sha in pins["libraries"].items()})
    for path,expected in inputs.items():
        if digest(path)!=expected:raise ValueError("Pinned classpath mismatch: "+str(path))
    cp=list(inputs)
    compiler=Path(shutil.which("javac"))
    ver=subprocess.check_output([str(compiler),"-version"],text=True).strip()
    if not ver.startswith("javac 17.") or digest(compiler)!=pins["compilerSha256"]:raise RuntimeError(ver)
    output=Path(output) if output is not None else PROJECT/"build"
    version = tomllib.loads((PROJECT / "src/main/resources/META-INF/mods.toml").read_text(encoding="utf-8"))["mods"][0]["version"]
    output.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(dir=output) as tmp:
        work=Path(tmp)
        classes=work/"classes";classes.mkdir()
        args=["--release","17","-proc:none","-encoding","UTF-8","-classpath",os.pathsep.join(map(str,cp)),
              "-d",str(classes),*map(str,sorted((PROJECT/"src/main/java").rglob("*.java")))]
        (work/"args").write_text("\n".join('"'+a.replace("\\","/")+'"' for a in args),encoding="utf-8")
        subprocess.run([str(compiler),"@args"],cwd=work,check=True)
        with zipfile.ZipFile(work/"out.jar","x") as z:
            for directory in [classes,PROJECT/"src/main/resources"]:
                for p in sorted(directory.rglob("*")):
                    if p.is_file():z.writestr(zipfile.ZipInfo(p.relative_to(directory).as_posix(),(2020,1,1,0,0,0)),p.read_bytes())
        dest=output/f"weaversjs-{version}.jar"
        shutil.copyfile(work/"out.jar",dest)
    manifest={"compiler":ver,"compilerSha256":digest(compiler),"compileClasspath":[{"file":p.name,"sha256":digest(p)} for p in cp],
              "jar":{"name":dest.name,"sha256":digest(dest)}}
    dest.with_name(f"{dest.stem}-manifest.json").write_text(json.dumps(manifest,indent=2),encoding="utf-8")
    print(manifest["jar"])
if __name__=="__main__":
    parser=argparse.ArgumentParser(description=__doc__)
    for key in ("mods","libraries","srg-jar","output"):
        parser.add_argument("--"+key,type=Path,required=True)
    args=parser.parse_args()
    build(args.mods.resolve(),args.libraries.resolve(),args.srg_jar.resolve(),args.output.resolve())
