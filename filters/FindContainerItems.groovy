import groovy.transform.Field
import net.querz.mcaselector.io.mca.ChunkData
import net.querz.nbt.CompoundTag
import net.querz.nbt.NBTUtil
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

@Field Logger LOGGER = LogManager.getLogger("FindContainerItems")
@Field List<String> foundContainers = Collections.synchronizedList(new ArrayList<String>())
@Field List<CompoundTag> itemTypes

void before() {
    matchMode = matchMode?.toUpperCase()
    if (!(matchMode in ["ANY", "ALL"])) {
        throw new IllegalArgumentException("matchMode must be 'ANY' or 'ALL'")
    }
    itemTypes = items.collect {
        var compound = NBTUtil.fromSNBT(it) as CompoundTag
        var id = compound.getStringOrDefault("id", ":")
        if (!id.contains(":")) compound.putString("id", "minecraft:$id")
        return compound
    }
    if (!itemTypes) {
        throw new IllegalArgumentException("No valid item SNBT patterns provided.")
    }
}

boolean filter(ChunkData data) {
    if (!itemTypes) return false

    var blockEntities = data.region?.data?.getListTag("block_entities") as List<CompoundTag>
    if (!blockEntities) return false

    var foundMatch = false
    for (var blockEntity in blockEntities) {
        if (!(blockEntity.getString("id") in containerIds)) continue

        var containerItems = blockEntity.getListTag("Items") as List<CompoundTag>
        if (!containerItems) continue

        var matchingItems = itemTypes.collect { itemType -> containerItems.any { item -> itemType.partOf(item) } }
        var matches = matchMode == "ALL" ? matchingItems.every { it } : matchingItems.any { it }
        if (!matches) continue

        foundMatch = true
        foundContainers.addLast(
            "${blockEntity.getInt("x")} ${blockEntity.getInt("y")} ${blockEntity.getInt("z")} | " +
            "${blockEntity.getString("id")}"
        )
    }
    return foundMatch
}

void after() {
    LOGGER.info("Found {} matching containers in the world.", foundContainers.size())

    fileName = fileName.replaceFirst("^~/+", System.getProperty("user.home"))
    var file = new File(fileName)
    if (!file.exists()) file.createNewFile()
    file.write(foundContainers.join("\n"))
}

/**                !! CODE ABOVE !!                **/
/** Usually, you don't need to edit anything here. **/


/**
 * Selects all chunks that contain a configured container with matching items.
 * Every property included in an item SNBT string must match.
 * Additionally, it outputs the coordinates and type of every matching container to a file.
 *
 * @type Chunk Filter (Ctrl + F)
 * @version 1.18+
 */
// The file to write the output to, relative to the mca directory
// Use `~` to refer to the user's home directory instead
@Field String fileName = "ContainersWithItems.txt"
// Item SNBT patterns to check for. All properties have to match.
@Field List<String> items = [
    '{"id":"minecraft:diamond","count":1}',
    // more item patterns ...
]
// ANY selects containers with at least one matching item
// ALL requires every item to match
@Field String matchMode = "ANY"
// Container block entity IDs to search
@Field List<String> containerIds = [
    "minecraft:chest",
    "minecraft:trapped_chest",
    "minecraft:barrel",
    "minecraft:shulker_box",
]
