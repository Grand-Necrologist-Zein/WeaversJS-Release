# Build the 1.0.0-alpha.1 release

The verified environment was Windows x64, Eclipse Temurin 17.0.21.1+2 and Python 3.11. The `javac` executable hash is part of the pin. Linux and macOS are outside this verified build scope.

1. Extract `weaversjs-1.0.0-alpha.1-source.zip` and put the pinned Java 17 compiler on PATH.
2. Obtain the seven compile-time mod JARs listed in `dependency-pins.json` separately. The installed JEI JAR supplies the compile-time API. The `--libraries` argument takes the Forge 47.4.28 library root. Generate the exact production SRG input using the matching ForgeGradle toolchain and compare it to the pin.
3. Run the offline builder in the source checkout. Use a distinct, empty output directory for each independent verification.

```text
python release_build.py --mods <compile-mods-dir> --libraries <forge-libraries-dir> --srg-jar <pinned-game-jar> --output <new-output-dir>
```

The builder checks every classpath digest and the compiler, compiles with `--release 17` and packages only generated original class files and listed source resources. Sorted entries and fixed timestamps make the JAR reproducible for those exact inputs. The JSON build manifest records the JAR hash and ordered classpath. Compare with the release's checksum manifest.

## Corresponding source

The proposed `v1.0.0-alpha.1` tag identifies the full publication checkout, including the gallery, current artwork credits and release notes. Its executable build inputs, `src/main/`, `dependency-pins.json` and `release_build.py`, match the reviewed source archive byte for byte. Attach the reviewed `weaversjs-1.0.0-alpha.1-source.zip` beside the reviewed JAR. The attached archive preserves the exact build-qualified snapshot and its earlier presentation text. GitHub's automatic tag archives export the full publication checkout. Use the tagged [credits](CREDITS.md) for the current artwork attribution.


Covered source recipients can obtain `weaversjs-1.0.0-alpha.1-source.zip` alongside the JAR. The proposed source tag is `v1.0.0-alpha.1`. Any authorized listing that hosts the executable independently should link directly to its matching public source archive. Preserve that link or include the archive when redistributing the executable. The JAR carries the unmodified LICENSE in `META-INF/LICENSE` and a corresponding-source notice in `META-INF/SOURCE.txt`. The upstream classpath is outside this source distribution. [Mozilla distribution FAQ](https://www.mozilla.org/en-US/MPL/2.0/FAQ/)
