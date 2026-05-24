package mod.pilot.better_cdu.data;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.Arrays;

import static mod.pilot.better_cdu.Better_cdu.parseLongToBinary;

public class LiveConversionArea {
    public LiveConversionArea(Level level, int x, int y, int z,
                              int radius, double chance, int reeval,
                              boolean sphere){
        this.level = level; random = level.random;
        this.x = x; this.y = y; this.z = z;
        this.radiusX = radius; this.radiusY = radius; this.radiusZ = radius;
        this.chance = chance;
        evalAt = reeval;
        this.sphere = sphere;

        int minorX = x - radiusX, minorZ = z - radiusZ;
        int majorX = x + radiusX, majorZ = z + radiusZ;
        this.minorX = minorX; this.minorY = y - radiusY; this.minorZ = minorZ;
        minorX >>= 4; minorZ >>= 4;
        majorX >>= 4; majorZ >>= 4;
        int diffX = (majorX - minorX) + 1, diffZ = (majorZ - minorZ) + 1;
        System.out.println("radius is [" + radiusX + ", " + radiusY + ", " + radiusZ + "], diff x,z is [" +diffX + ", " +diffZ + "], chunk array size should be [" + diffX * diffZ + "]");
        chunkArray = new LevelChunk[diffX * diffZ];
        chunkCountZ = diffZ;

        int diameter = (radius * 2) + 1;
        booleanCache = new long[((diameter * diameter * diameter) / 64) + 1];
        preEval = true;
    }
    public LiveConversionArea(Level level, int x, int y, int z,
                              int radiusX, int radiusY, int radiusZ,
                              double chance, int reeval){
        this.level = level; random = level.random;
        this.x = x; this.y = y; this.z = z;
        this.radiusX = radiusX; this.radiusY = radiusY; this.radiusZ = radiusZ;
        this.chance = chance;
        evalAt = reeval;
        this.sphere = false;

        int minorX = x - radiusX, minorZ = z - radiusZ;
        int majorX = x + radiusX, majorZ = z + radiusZ;
        this.minorX = minorX; this.minorY = y - radiusY; this.minorZ = minorZ;
        minorX >>= 4; minorZ >>= 4;
        majorX >>= 4; majorZ >>= 4;
        int diffX = (majorX - minorX) + 1, diffZ = (majorZ - minorZ) + 1;
        System.out.println("radius is [" + radiusX + ", " + radiusY + ", " + radiusZ + "], diff x,z is [" +diffX + ", " +diffZ + "], chunk array size should be [" + diffX * diffZ + "]");
        chunkArray = new LevelChunk[diffX * diffZ];
        chunkCountZ = diffZ;

        int diameterX = (radiusX * 2) + 1,
                diameterY = (radiusY * 2) + 1,
                diameterZ = (radiusZ * 2) + 1;
        booleanCache = new long[((diameterX * diameterY * diameterZ) / 64) + 1];
        preEval = true;
    }
    public int x, y, z;
    public int minorX, minorY, minorZ;
    public int radiusX, radiusY, radiusZ;
    public double chance;

    public boolean sphere;

    public RandomSource random;

    public Level level;
    public LevelChunk activeChunk;
    public LevelChunkSection activeSection;

    public int chunkCountZ;
    public LevelChunk[] chunkArray;
    public LevelChunk getChunk(int relativeX, int relativeZ){
        System.out.println("GETTING CHUNK RELATIVE[" + relativeX + ", " + relativeZ + ']');
        int arrayIndex = (relativeX * chunkCountZ) + relativeZ;
        LevelChunk chunk = chunkArray[arrayIndex];
        if (chunk == null){
            int chunkX = (minorX >> 4) + relativeX, chunkZ = (minorZ >> 4) + relativeZ;
            chunk = chunkArray[arrayIndex] =
                    (LevelChunk)level.getChunk(chunkX, chunkZ,
                            ChunkStatus.FULL, true);
        }
        return chunk;
    }

    public boolean preEval;
    public int evalCycle = 0;
    public int evalAt;
    long[] booleanCache;

    public void tick(){
        if (preEval) evaluateStatusOfAll();
        if (evalCycle++ == evalAt) evalCycle = 0;
        convertCycle();
    }

    public void evaluateStatusOfAll() {
        int evalCount = 0;
        int xMax = minorX + (radiusX * 2),
                yMax = minorY + (radiusY * 2),
                zMax = minorZ + (radiusZ * 2);

        int chunkX = 0, chunkZ;
        //Corrective-- the for loop attempts to step forward if it thinks
        // it crosses a line, but it will incorrectly jump if the minor is
        // at relative 0, so this offsets it to preemptively recorrect it
        if (minorX % 16 == 0) chunkX--;
        //Preempting the Z axis externally is impossible due to how it is nested,
        // so instead set a flag to reference in-loop
        boolean overcorrectZ = minorZ % 16 == 0;

        long word = booleanCache[0], ink = 1L;
        for (int cX = minorX; cX <= xMax; cX++){
            chunkZ = 0;
            if (cX % 16 == 0) chunkX++;
            System.out.println("X CYCLE [" + (cX - minorX) + "], chunk relative is [" + chunkX + ", " + chunkZ + "]");
            activeChunk = getChunk(chunkX, chunkZ);
            activeSection = getSection(minorY);
            for (int cY = minorY; cY <= yMax; cY++){
                int minHeight = level.getMinBuildHeight();
                if (cY < minHeight) {
                    int diffZ = (minHeight - cY) * (zMax - minorZ);
                    evalCount += diffZ;
                    cY = minHeight;
                    continue;
                }
                if (chunkZ != 0) {
                    chunkZ = 0;
                    activeChunk = getChunk(chunkX, chunkZ);
                    activeSection = getSection(cY);
                } else if (cY % 16 == 0) activeSection = getSection(cY);
                for (int cZ = minorZ; cZ <= zMax; cZ++) {
                    if (overcorrectZ && cZ == minorZ) chunkZ--;
                    if (cZ % 16 == 0){
                        chunkZ++;
                        activeChunk = getChunk(chunkX, chunkZ);
                        activeSection = getSection(cY);
                    }
                    System.out.println("Z CYCLE [" + (cZ - minorZ) + "], chunk relative is [" + chunkX + ", " + chunkZ + "]");
                    if (evalCount % 64 == 0) {
                        int index = evalCount >> 6;
                        if (evalCount != 0) booleanCache[index - 1] = word;
                        word = booleanCache[index];
                        ink = 1L;
                    }
                    if (sphereCheck(cX, cY, cZ) &&
                            isBlockConvertible(toChunkContext(cX), toChunkContext(cY), toChunkContext(cZ))){
                        System.out.println("BLOCK WAS CONVERTIBLE AT [" +cX + ", " + cY + ", " + cZ + "]");
                        word |= ink;
                    }
                    ink <<= 1;
                    evalCount++;
                }
            }

        }

        booleanCache[evalCount >> 6] = word;
        System.out.println("[CONVERSION AREA] SUCCESSFULLY preset [" + evalCount + "] positions!");
        System.out.println("cache: " + bitArrayToString(booleanCache));
        preEval = false;
    }

    public void convertCycle() {
        //Are we gonna reevaluate invalidated blocks this cycle?
        boolean reeval = evalCycle == evalAt;
        if (!reeval){
            //If the cache is ENTIRELY empty, just don't even bother.
            boolean flag = true;
            for (long w : booleanCache) {
                if (w != 0) {
                    flag = false;
                    break;
                }
            }
            if (flag) return;
        }

        //Amount of blocks we've evaluated so far,
        // used to keep track of bit/word index in the cache
        int evalCount = 0;
        int xMax = minorX + (radiusX * 2),
                yMax = minorY + (radiusY * 2),
                zMax = minorZ + (radiusZ * 2);

        int chunkX = 0, chunkZ;
        //Corrective-- the for loop attempts to step forward if it thinks
        // it crosses a line, but it will incorrectly jump if the minor is
        // at relative 0, so this offsets it to preemptively recorrect it
        if (minorX % 16 == 0) chunkX--;
        //Preempting the Z axis externally is impossible due to how it is nested,
        // so instead set a flag to reference in-loop
        boolean overcorrectZ = minorZ % 16 == 0;

        //Define and access the first "word" in the cache,
        // as well as the "ink" to use when read/writing
        long word = booleanCache[0], ink = 1L;
        for (int cX = minorX; cX <= xMax; cX++){
            chunkZ = 0; //Set chunkZ to 0 every cycle
            //if we have crossed a chunk border, update the x relative
            if (cX % 16 == 0) chunkX++;
            //Update both active chunk references
            // this could probably be improved with an if check
            // to only reassign if we cross any chunk...
            activeChunk = getChunk(chunkX, chunkZ); /**/
            activeSection = getSection(minorY); /**/
            for (int cY = minorY; cY <= yMax; cY++){
                //If we are below the world, jump forward in the cache and eval other spots
                int minHeight = level.getMinBuildHeight();
                if (cY < minHeight){
                    int diffZ = (minHeight - cY) * (zMax - minorZ);
                    evalCount += diffZ;
                    cY = minHeight;
                    continue;
                }
                //^^ cycle up Y axis, vv then reassign evaluated section if we cross
                if (chunkZ != 0) {
                    chunkZ = 0;
                    activeChunk = getChunk(chunkX, chunkZ);
                    activeSection = getSection(cY);
                } else if (cY % 16 == 0) activeSection = getSection(cY);
                for (int cZ = minorZ; cZ <= zMax; cZ++) {
                    //^^ cycle up Z axis, vv preemptively correct axis if needed
                    if (overcorrectZ && cZ == minorZ) chunkZ--;
                    //If we cross chunk boundaries along the Z axis...
                    if (cZ % 16 == 0){
                        //...update all relevant variables
                        chunkZ++;
                        activeChunk = getChunk(chunkX, chunkZ);
                        activeSection = getSection(cY);
                    }
                    //If we've evaluated an entire word...
                    if (evalCount % 64 == 0) {
                        //get the index of the next word
                        int index = evalCount >> 6;
                        //store the previously written to word in the cache
                        // (if statement to prevent accessing index -1)
                        if (evalCount != 0) booleanCache[index - 1] = word;
                        word = booleanCache[index]; //Grab the new word
                        System.out.println("NEW WORD[" + parseLongToBinary(word, true) + ']');
                        ink = 1L; //and reset the ink
                    }
                    //If our wanted bit (as defined by the mask) is 1, AND it meets rng...
                    if ((word & ink) != 0){
                        //(Random chance check is NOT merged with the bit check
                        // because we don't want to reeval this block
                        // if it doesn't get converted just because of random chance)
                        if (chance == 1 || random.nextDouble() <= chance) {
                            System.out.println("Attempting to convert a block, word is " + parseLongToBinary(word, true) + ", ink is[" + parseLongToBinary(ink, true) + "], masked is [" + parseLongToBinary(word & ink, true) + "]");
                            convertBlock(cX, cY, cZ); //...convert the block...
                            word &= ~ink; //...and update the cache
                        }
                    } else /*otherwise,*/ if (reeval && sphereCheck(cX, cY, cZ)
                            && isBlockConvertible(
                            toChunkContext(cX), toChunkContext(cY), toChunkContext(cZ))){
                        //^^ check if we are reevaluating this cycle ("reeval")
                        // and if this block is convertible, update the cache if so
                        word |= ink;
                    }
                    ink <<= 1; //Finally, "step" the ink
                    evalCount++; //and update the evaluation count
                }
            }
        }
        //Don't forget to update the last cache word!
        // the method to update the cache is invoked within the for statement
        // whenever we cross a threshold, so we need to manually update the last cache word
        booleanCache[evalCount >> 6] = word;
        System.out.println("[CONVERSION AREA] Finished convert cycle! Cache: " + bitArrayToString(booleanCache));
    }

    public boolean sphereCheck(int worldX, int worldY, int worldZ){
        if (sphere){
            double sqrX, sqrY, sqrZ;
            sqrX = x - worldX; sqrY = y - worldY; sqrZ = z - worldZ;
            sqrX *= sqrX; sqrY *= sqrY; sqrZ *= sqrZ;
            if (Math.sqrt(sqrX + sqrY + sqrZ) > radiusX) {
                System.out.println("position[" +worldX + ", " + worldY + ", " + worldZ + "] is out of range!");
                return false;
            }
        }
        return true;
    }
    public boolean isBlockConvertible(int relX, int relY, int relZ){
        BlockState bState = activeSection.getBlockState(relX, relY, relZ);
        if (bState.isAir()){
            System.out.println("CONVERSION AREA] Block [" +relX + ", " + relY + ", " + relZ + "] was AIR");
            return false;
        }
        else {
            boolean flag = ConversionConfigParser.DEFAULT_RULESET.hasConvertedForm(bState.getBlock());
            System.out.println("CONVERSION AREA] Block [" +relX + ", " + relY + ", " + relZ + "] conversion check returned: " + flag);
            return flag;
        }
    }
    public void convertBlock(int worldX, int worldY, int worldZ){
        System.out.println("ATTEMPTING TO CONVERT BLOCK["+worldX + ", "+worldY + ", "+worldZ+"]");
        int relX = toChunkContext(worldX),
                relY = toChunkContext(worldY),
                relZ = toChunkContext(worldZ);
        Block block = activeSection.getBlockState(relX, relY, relZ).getBlock();
        BlockState bState = ConversionConfigParser.DEFAULT_RULESET.getConverted(block);
        if (bState != null){
            BlockState oldState = activeSection.getBlockState(relX, relY, relZ);
            bState = activeSection.setBlockState(relX, relY, relZ, bState);
            BlockPos bPos = new BlockPos(worldX,worldY,worldZ);
            level.sendBlockUpdated(bPos, oldState, bState, 0);
            level.onBlockStateChange(bPos, oldState, bState);
        } else System.err.println("[CONVERSION AREA] FAILED to replace block at ["+worldX + ", "+worldY + ", "+worldZ+"] because [" + block + "] did not have a defined conversion in the ruleset!");
    }

    public static int toChunkContext(int coordinate){
        int remainder = coordinate % 16;
        return remainder + (remainder < 0 ? 16:0);
    }
    public LevelChunkSection getSection(int worldY){
        return activeChunk.getSection(activeChunk.getSectionIndex(worldY));
    }

    private static String bitArrayToString(long[] bits){
        StringBuilder builder = new StringBuilder("[");
        for (long word : bits){
            builder.append(parseLongToBinary(word, true))
                    .append(", ");
        }
        builder.setLength(builder.length() - 2);
        return builder.append("]").toString();
    }
}
