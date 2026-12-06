// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// These examples opt in recipe by recipe. Ingredient tags decide matching at reload.
ServerEvents.recipes(event => {
    var result = {item:'minecraft:paper',count:3,nbt:'{CustomModelData:7}'};
    event.recipes.weaversjs.quality_shapeless(result,['#minecraft:wool','minecraft:string'],
        {mode:'inherit',calculation:'lowest',ungraded:0}).id('example:quality/weakest');

    event.recipes.weaversjs.quality_shaped(result,['AB'],
        {A:'minecraft:copper_ingot',B:'minecraft:iron_ingot'},
        {mode:'inherit',calculation:'highest'}).id('example:quality/strongest');

    // Average is the existing mode. An absent grade contributes two in this recipe.
    event.recipes.weaversjs.quality_shapeless(result,['minecraft:sugar','minecraft:feather'],
        {mode:'inherit',calculation:'average',ungraded:2}).id('example:quality/average_with_default');
});
