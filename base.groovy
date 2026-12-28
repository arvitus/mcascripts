import groovy.transform.Field
import net.querz.mcaselector.io.mca.ChunkData
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

@Field Logger LOGGER = LogManager.getLogger("ScriptLogger")

// called once before all filter or apply calls
void before() {}

// called for every (selected) chunk, returns whether to select the chunk or not, data cannot be modified
boolean filter(ChunkData chunkData) {
    return true
}

// called for every selected chunk, data can be modified
void apply(ChunkData chunkData) {}

// called once after all filter or apply calls
void after() {}

/**                !! CODE ABOVE !!                **/
/** Usually, you don't need to edit anything here. **/


/**
 * Description
 *
 * @type Change NBT (Ctrl + N)
 * @version 1.18+
 */

// Comment
@Field String someStaticField = "someValue"