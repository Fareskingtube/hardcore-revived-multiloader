package io.github.fareskingtube.hardcore_revived.block.entity.custom;

import com.mojang.authlib.GameProfile;
import io.github.fareskingtube.hardcore_revived.block.entity.ImplementedInventory;
import io.github.fareskingtube.hardcore_revived.block.entity.ModBlockEntities;
import io.github.fareskingtube.hardcore_revived.block.entity.TickableBlockEntity;
import io.github.fareskingtube.hardcore_revived.component.ModDataComponentTypes;
import io.github.fareskingtube.hardcore_revived.item.ModItems;
import io.github.fareskingtube.hardcore_revived.multiblock.ModMultiblocks;
import io.github.fareskingtube.hardcore_revived.persistent.DeadPlayersState;
import io.github.fareskingtube.hardcore_revived.persistent.QueuedPlayer;
import io.github.fareskingtube.hardcore_revived.persistent.RevivalQueueState;
import io.github.fareskingtube.hardcore_revived.sounds.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

public class RevivalAltarBlockEntity extends BlockEntity implements ImplementedInventory, TickableBlockEntity {
    private final NonNullList<ItemStack> inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    public static final int MAX_CRAFT_TIME = 180;
    private boolean isMultiblock = false;
    private int ticks = 0;
    private float prevRotation = 0;
    private float rotation = 0;
    private float prevHeight = 0.0F;
    private float height = 0.0F;
    private boolean heightBobUp = true;
    protected final ContainerData containerData;
    private boolean isCrafting = false;
    private int craftingDuration = 0;
    private int prevCraftingDuration = 0;

    public RevivalAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REVIVAL_ALTAR_BE, pos, state);

        this.containerData = new ContainerData() {
            @Override
            public int get(int i) {
                return switch (i) {
                    case 0 -> RevivalAltarBlockEntity.this.isCrafting ? 1 : 0;
                    case 1 -> RevivalAltarBlockEntity.this.craftingDuration;
                    default -> 0;
                };
            }

            @Override
            public void set(int i, int value) {
                switch (i) {
                    case 0 -> RevivalAltarBlockEntity.this.isCrafting = value != 0;
                    case 1 -> RevivalAltarBlockEntity.this.craftingDuration = value;
                }
            }

            @Override
            public int getCount() {
                return 2;
            }
        };

    }


    @Override
    public void tick() {
        if (this.getLevel() == null) return;
        this.prevRotation = this.rotation;
        this.rotation = this.rotation + 5f % 360f;
        this.prevHeight = this.height;

        Level world = this.getLevel();

        if (isCrafting()) {
            increaseCraftDuration();
            if (!world.isClientSide()) {
                setChanged();
                if (hacCraftFinished()) {
                    stopCraft();
                    revivePlayer();
                }
            }
        } else if (!world.isClientSide()) {
            stopCraft();
        }


        if (this.height >= 0.3f) {
            this.heightBobUp = false;
        } else if (this.height <= 0) {
            this.heightBobUp = true;
        }

        this.height += this.heightBobUp ? 0.005f : -0.005f;


        if (this.ticks++ % 20 == 0) {
            boolean currentIsMultiblock = isMultiblock(world, this.getBlockPos());
            if (this.isMultiblock && !currentIsMultiblock) {
                world.playSound(null, this.worldPosition, ModSounds.PUNCH, SoundSource.BLOCKS, 1F, 1F);
                this.removeQueuedPlayer();
            }
            this.isMultiblock = currentIsMultiblock;
            if (this.isMultiblock && !this.getItem(0).isEmpty()) {
                this.queuePlayerRevival();
            }
        }

        if (this.isMultiblock) {
            if (world.isClientSide()) {
                spawnParticles(world);
                spawnCherryBlossomParticle(world);
            } else {
                applyEffectsToNearbyPlayers(world);
            }
        }
    }

    // Claude made most of both of those particle spawning methods (SCGF: Small Calude Generated Function)
    private void spawnParticles(Level world) {
        if (this.ticks % 4 != 0) return; // every 2 ticks for density

        RandomSource random = world.getRandom();
        BlockPos pos = this.getBlockPos();

        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY() + 0.5;
        double centerZ = pos.getZ() + 0.5;

        for (int i = 0; i < 8; i++) {
            double x = centerX + (random.nextDouble() * 11 - 5.5);
            double y = centerY + 0.5 + random.nextDouble() * 6;
            double z = centerZ + 0.5 + (random.nextDouble() * 11 - 5.5);

            double dx = centerX - x;
            double dy = centerY - y;
            double dz = centerZ - z;

            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);

            double speed = 0.05;
            double vx = (dx / length) * speed;
            double vy = (dy / length) * speed;
            double vz = (dz / length) * speed;


            world.addParticle(
                    ParticleTypes.ASH,
                    x, y, z,
                    vx,
                    vy,
                    vz
            );

        }
    }

    private void spawnCherryBlossomParticle(Level world) {
        // Only runs every few ticks to avoid overwhelming the client
        if (this.ticks % 20 != 0) return;

        RandomSource random = world.getRandom();
        BlockPos pos = this.getBlockPos();

        // Spawns particles in a radius around the center block
        for (int i = 0; i < 3; i++) {
            double x = pos.getX() + 0.5 + (random.nextDouble() * 11 - 5.5);
            double y = pos.getY() + 5 + random.nextDouble() * 2;
            double z = pos.getZ() + 0.5 + (random.nextDouble() * 11 - 5.5);

            world.addParticle(
                    ParticleTypes.CHERRY_LEAVES, // swap for any ParticleTypes constant you like
                    x, y, z,
                    (random.nextDouble() - 0.5) * 0.05, -0.05, (random.nextDouble() - 0.5) * 0.05
            );
        }
    }

    private void applyEffectsToNearbyPlayers(Level world) {
        // Only apply effects once per second (every 20 ticks)
        if (this.ticks % 80 != 0) return;

        BlockPos pos = this.getBlockPos();
        double radius = 5.5;


        // Get all players within radius
        List<Player> players = world.getEntitiesOfClass(
                Player.class,
                new AABB(pos).inflate(radius),
                player -> true
        );

        players.sort(Comparator.comparingDouble(p ->
                p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5)
        ));

        for (Player player : players) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.REGENERATION, // swap for any StatusEffects constant
                    120,   // duration in ticks
                    0,    // amplifier (0 = level I, 1 = level II, etc.)
                    true, // ambient (true makes particles more transparent, like beacons)
                    true,  // show particles
                    true   // show icon in HUD
            ));
        }
    }

    public void revivePlayer() {
        Level world = this.getLevel();

        if (world == null) return;

        if (!this.isMultiblock(world, this.getBlockPos())) return;

        MinecraftServer server = world.getServer();

        if (server == null) return;

        RevivalQueueState state = RevivalQueueState.get(server);

        QueuedPlayer queuedPlayer = state.getPlayer(this.worldPosition, world.dimension());

        GameProfile profile = this.getItem(0).get(ModDataComponentTypes.SELECTED_PLAYER);

        if (profile == null) return;

        if (!queuedPlayer.player().getId().equals(profile.getId())) return;

        ServerPlayer player = server.getPlayerList().getPlayer(queuedPlayer.player().getId());

        if (player == null) return;

        boolean isHeart = this.inventory.getFirst().getItem() == ModItems.HARDCORE_HEART;

        if (isHeart && player instanceof ServerPlayer serverPlayer && serverPlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
            setItem(0, ItemStack.EMPTY);
            setChanged();
            serverPlayer.teleportTo(
                    (ServerLevel) world,
                    worldPosition.getX() + 0.5,
                    worldPosition.getY() + 1,
                    worldPosition.getZ() + 0.5,
                    180,
                    0
            );
            serverPlayer.setGameMode(GameType.SURVIVAL);
            world.playSound(null, worldPosition, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1F, 1F);
            if (world instanceof ServerLevel serverWorld) {
                serverWorld.sendParticles(
                        ParticleTypes.TOTEM_OF_UNDYING,
                        serverPlayer.getX(), serverPlayer.getY() + 1, serverPlayer.getZ(),
                        30,
                        0.5, 0.5, 0.5,
                        0.1
                );
            }
            DeadPlayersState.get(server).removeDeadPlayer(player.getUUID());
            state.removeQueuedPlayer(player.getUUID(), this.getBlockPos(), world.dimension());
        }
    }

    public void increaseCraftDuration() {
        this.prevCraftingDuration = this.craftingDuration;
        this.craftingDuration++;
    }

    public void startCraft() {
        if (level == null || level.isClientSide || isCrafting || getItem(0).isEmpty()) return;
        this.isCrafting = true;
        this.craftingDuration = 0;
        this.prevCraftingDuration = 0;
        syncToClient();
    }

    public void stopCraft() {
        if (!isCrafting && craftingDuration == 0) return;
        this.craftingDuration = 0;
        this.prevCraftingDuration = 0;
        this.isCrafting = false;
        syncToClient();
    }

    public int getCraftDuration() {
        return this.craftingDuration;
    }

    public int getPrevCraftingDuration() {
        return this.prevCraftingDuration;
    }

    public boolean isCrafting() {
        return this.isCrafting;
    }

    public boolean hacCraftFinished() {
        return this.craftingDuration >= MAX_CRAFT_TIME;
    }


    @Override
    public NonNullList<ItemStack> getItems() {
        return inventory;
    }

    public boolean isMultiblock(Level world, BlockPos pos) {
        boolean validateMultiblock = ModMultiblocks.REVIVAL_ALTAR_MULTIBLOCK.validate(world, pos.below(), Rotation.NONE);

        if (!this.isMultiblock && validateMultiblock) {
            world.playSound(null, pos, ModSounds.BIND, SoundSource.BLOCKS, 1F, 1F);
        }

        return validateMultiblock;
    }

    public void placeMultiblock(Player player, Level level) {

        if (player.isCreative() && !this.isMultiblock(level, this.getBlockPos())) {
            ModMultiblocks.REVIVAL_ALTAR_MULTIBLOCK.place(level, this.getBlockPos().below(), Rotation.NONE);
        }
    }

    public boolean getIsMultiblock() {
        return isMultiblock;
    }

    public void queuePlayerRevival() {
        if (!this.isMultiblock) return;

        if (this.level == null) return;
        MinecraftServer server = this.level.getServer();
        if (server == null) return;
        ItemStack stack = this.getItem(0);
        GameProfile player = stack.get(ModDataComponentTypes.SELECTED_PLAYER);
        if (player == null) return;

        RevivalQueueState.get(server).addQueuedPlayer(new QueuedPlayer(player, this.getBlockPos(), this.level.dimension()));

        if (server.getPlayerList().getPlayer(player.getId()) != null) {
            startCraft();
        }
    }

    public void removeQueuedPlayer() {
        if (this.level == null) return;
        MinecraftServer server = this.level.getServer();
        if (server == null) return;

        RevivalQueueState.get(server).removeQueuedPlayer(this.getBlockPos(), level.dimension());
    }

    public float getRotation() {
        return rotation;
    }

    public float getPrevRotation() {
        return prevRotation;
    }

    public float getPrevHeight() {
        return prevHeight;
    }

    public float getHeight() {
        return height;
    }

    public float getRenderHeight(RevivalAltarBlockEntity entity, float tickDelta) {
        float delta = entity.getHeight() - entity.getPrevHeight();

        return entity.getPrevHeight() + delta * tickDelta;
    }

    public float getRenderCraftDuration(RevivalAltarBlockEntity entity, float tickDelta) {
        if (!isCrafting()) return 0;

        float delta = entity.getCraftDuration() - entity.getPrevCraftingDuration();

        return entity.getPrevCraftingDuration() + delta * tickDelta;
    }


    public float getRenderingRotation(RevivalAltarBlockEntity entity, float tickDelta) {
        float delta = entity.getRotation() - entity.getPrevRotation();
        if (delta < -180) delta += 360; // Triggers every rotation
        if (delta > 180) delta -= 360;
        return entity.getPrevRotation() + delta * tickDelta;
    }

    private void syncToClient() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public void setChanged() {
        super.setChanged();

        if (level != null) {
            level.blockEntityChanged(worldPosition);

            if (!level.isClientSide) {
                level.sendBlockUpdated(
                        worldPosition,
                        getBlockState(),
                        getBlockState(),
                        Block.UPDATE_ALL
                );
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.saveAdditional(nbt, registryLookup);

        nbt.putBoolean("isCrafting", isCrafting);
        nbt.putInt("craftDuration", craftingDuration);
        nbt.putInt("ticks", this.ticks);
        nbt.putBoolean("isMultiBlock", this.isMultiblock);
        ContainerHelper.saveAllItems(nbt, inventory, registryLookup);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.loadAdditional(nbt, registryLookup);

        this.isCrafting = nbt.getBoolean("isCrafting");
        this.craftingDuration = nbt.getInt("craftDuration");
        this.ticks = nbt.getInt("ticks");
        this.isMultiblock = nbt.getBoolean("isMultiblock");
        inventory.set(0, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(nbt, inventory, registryLookup);
    }


    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
        return saveWithoutMetadata(registryLookup);
    }
}
