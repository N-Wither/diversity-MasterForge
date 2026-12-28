#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
scratch="$(mktemp -d "${TMPDIR:-/tmp}/masterforge-part-production.XXXXXX")"
log="$scratch/run.log"
soak_rounds="${MF_SOAK_ROUNDS:-0}"
printf '%s\n' 'eula=true' > "$scratch/eula.txt"
printf '%s\n' 'server-ip=127.0.0.1' 'server-port=0' 'online-mode=false' \
  'view-distance=3' 'simulation-distance=3' 'pause-when-empty-seconds=0' 'generate-structures=false' 'level-type=minecraft:flat' \
  'generator-settings={"layers":[{"height":1,"block":"minecraft:bedrock"},{"height":2,"block":"minecraft:dirt"},{"height":1,"block":"minecraft:grass_block"}],"biome":"minecraft:plains"}' \
  > "$scratch/server.properties"
fixture="$scratch/world/datapacks/fuel-check"
mkdir -p "$fixture/data/masterforge_test/recipe" "$fixture/data/masterforge_test/masterforge/tool_material"
printf '%s\n' '{"pack":{"min_format":121,"max_format":121,"description":"Fuel regression fixture"}}' > "$fixture/pack.mcmeta"
printf '%s\n' '{"type":"masterforge:melting","ingredient":"minecraft:amethyst_shard","result":{"id":"masterforge:molten_iron","amount":90},"temperature":1800}' > "$fixture/data/masterforge_test/recipe/hot_melting.json"
printf '%s\n' '{"ingredient":"minecraft:nether_star","base":"iron","color":16777215,"head_durability":1000000,"speed":1,"attack":1,"handle_multiplier":100,"extra_durability":1000000,"armor":{"core_durability":100000,"core_multiplier":10,"plates_durability":100000,"trim_durability":100000}}' > "$fixture/data/masterforge_test/masterforge/tool_material/extreme_armor.json"
mkdir -p "$fixture/data/masterforge/recipe/modifiers" "$fixture/data/masterforge_test/tags/item"
printf '%s\n' '{"values":["masterforge:pickaxe"]}' > "$fixture/data/masterforge_test/tags/item/picks.json"
printf '%s\n' '{"values":["minecraft:oak_planks"]}' > "$fixture/data/masterforge_test/tags/item/oak.json"
printf '%s\n' '{"type":"masterforge:modifier","result":"masterforge:shulking","targets":["#masterforge_test:picks"],"max_level":2,"per_level":4,"slot":"ability","once":true,"variants":[{"inputs":["#minecraft:planks","#masterforge_test:oak"],"points":4}]}' > "$fixture/data/masterforge/recipe/modifiers/shulking.json"
mkdir -p "$fixture/data/masterforge/masterforge/tool_material"
printf '%s\n' '{"ingredient":"minecraft:blaze_rod","base":"blaze","color":123456,"head_durability":0,"speed":0,"attack":0,"projectile":{"shaft_multiplier":0.8,"bonus_rounds":3},"traits":[{"id":"masterforge:xp_mend","parts":["masterforge:arrow_shaft"]},{"id":"masterforge:collect","parts":["other:arrow_shaft"]},{"id":"masterforge:hovering","parts":["masterforge:arrow_shaft"]},{"id":"masterforge:magnetic","parts":["masterforge:all"],"level":4},{"id":"masterforge:magnetic","parts":["masterforge:arrow_shaft"],"level":1}],"parts":["masterforge:arrow_shaft","masterforge:bowstring"]}' > "$fixture/data/masterforge/masterforge/tool_material/blaze.json"
printf 'Test log: %s\n' "$log"
./gradlew runServer --offline --no-daemon -I tests/part-production.init.gradle \
  -Dmasterforge.smoke.dir="$scratch" -Dmasterforge.soak.rounds="$soak_rounds" > "$log" 2>&1 || { tail -75 "$log"; exit 1; }
# A crashed server can still return a successful Gradle exit code.
if grep -E 'java.lang.AssertionError|Encountered an unexpected exception' "$log"; then
  exit 1
fi
for suite in MATERIAL_BALANCE MATERIAL_UPGRADES EMBOSSMENT SLIME_ISLAND \
  GADGET RACK WOOD_TRANSPORT FANCY_FRAME SPAGHETTI SLIME_CHANNEL METAL_FORMS \
  CASTING_INTERACTIONS FORGE_BASES ADVANCED_TOOL MELEE_TOOLS FORGE CRAFTING_STATION \
  RANGED MATERIAL_PARTS MODIFIER_PACK UPGRADE_TRAITS MODIFIER MOLTEN_TRANSFER \
  SEARED_GLASS SEARED_MASONRY NETHER_METALS FRACTIONAL_ALLOYS CASTING MOLTEN_BUCKETS \
  NONMETAL_CASTING SEARED_FURNACE TINKER_TANK FOUNDRY_ROUTE MAXIMUM_SMELTERY PART_PRODUCTION
do
  grep -w "${suite}_CHECK_PASSED" "$log" || { echo "Missing check: $suite" >&2; exit 1; }
done

if [ "$soak_rounds" -gt 0 ]; then
  grep -F "FOUNDRY_SOAK_PASSED: $soak_rounds " "$log"
fi
