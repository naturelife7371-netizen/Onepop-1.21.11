package rina.onepop.club.client.manager.world;

import me.rina.turok.util.TurokTick;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import rina.onepop.club.api.manager.Manager;
import rina.onepop.club.api.util.entity.PlayerUtil;
import rina.onepop.club.api.util.world.BlockUtil;
import rina.onepop.club.api.util.world.BlocksUtil;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * @author SrRina
 * @since 14/04/2021 at 23:17
 **/
public class BlockManager extends Manager {
    public static BlockManager INSTANCE;

    private static final Minecraft mc = Minecraft.getInstance();

    private final ArrayList<BlockPos> playerSurroundBlockList = new ArrayList<>();
    private Level world;

    private final TurokTick crystalStamp = new TurokTick();

    private int crystalAmount;
    private int lastCrystalAmount;

    private final Set<Integer> confirmedHitList = new HashSet<>();

    public BlockManager() {
        super("Block Manager", "Manages blocks in world.");

        INSTANCE = this;
    }

    public ArrayList<BlockPos> getPlayerSurroundBlockList() {
        return playerSurroundBlockList;
    }

    public static ArrayList<BlockPos> getAirSurroundPlayer() {
        return INSTANCE.getPlayerSurroundBlockList();
    }

    public static int getCrystalsPerSecond() {
        return INSTANCE.lastCrystalAmount;
    }

    @Listener
    public void onPacketReceive(PacketEvent.Receive event) {
        // 1.21.11: packet internals changed; crystal-per-second tracking stubbed.
    }

    @Listener
    public void onPacketSend(PacketEvent.Send event) {
        // 1.21.11: packet internals changed; crystal-per-second tracking stubbed.
    }

    @Override
    public void onUpdateAll() {
        this.world = mc.level;

        if (this.world == null || mc.player == null) {
            return;
        }

        this.updateCrystalsPerSecond();
        this.updateSurroundPlayerList();
    }

    public void updateCrystalsPerSecond() {
        if (this.crystalStamp.isPassedMS(1000)) {
            this.lastCrystalAmount = this.crystalAmount;
            this.crystalAmount = 0;

            this.crystalStamp.reset();
        }
    }

    public void updateSurroundPlayerList() {
        this.playerSurroundBlockList.clear();

        BlockPos player = BlockUtil.BLACK_LIST.contains(BlockUtil.getBlock(PlayerUtil.getBlockPos())) ? PlayerUtil.getBlockPos().offset(0, 1, 0) : PlayerUtil.getBlockPos();

        for (BlockPos add : BlocksUtil.FULL_SURROUND) {
            final BlockPos offset = player.offset(add);

            int diffY = offset.getY() - player.getY();

            if (diffY == -1 && (!BlockUtil.isAir(offset.above()) || BlockUtil.isPlaceableExcludingBlackList(offset.above()))) {
                continue;
            }

            if (diffY == 1 && BlockUtil.isAir(offset.above())) {
                continue;
            }

            if (player.below().equals(offset) && BlockUtil.isAir(offset) && !BlockUtil.isAir(offset.below())) {
                continue;
            }

            if (BlockUtil.isAir(offset) && BlockUtil.isPlaceableExcludingBlackList(offset)) {
                this.playerSurroundBlockList.add(offset);
            }
        }
    }
}
