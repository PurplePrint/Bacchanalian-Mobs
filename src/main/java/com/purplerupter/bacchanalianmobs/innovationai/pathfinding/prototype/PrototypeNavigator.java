package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.prototype;

import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallIsPossible;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.path.PathContainer;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util.IAdvancedNavigator;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util.INavSerializerGetter;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util.INavigatorSerializer;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class PrototypeNavigator extends PathNavigate implements IAdvancedNavigator {

    /*
    Fields
     */

    // Objects

    // TODO разделение на кэшированный и актуальный World для многопотока
    private WorldDataProvider world;

    // TODO разделение на кэшированный и актуальный Entity для многопотока
    private final EntityLivingDataProvider entity;

    private INavigatorSerializer serializer;

    // Data storages

    /**
     * Сторонний код взаимодействует с PathNavigate, отправляя ему 'setPath(Path somePath)'.
     * Это требует "не совсем чистого" приёма для совместимости: Хранить все мои кастомные данные
     * внутри объекта, расширяющего класс Path, как бы поверх него.
     * Так же, некоторый сторонний код читает Path 'PathNavigate#getPath()' - для таких случаев мне нужно
     * держать виртуальный объект Path, представляющий мою кастомную структуру текущего пути как понятный ванильный объект.
     */
    private PathContainer pathContainer;

    private final Object currentPathMonitor = new Object();


    /*
    Constructor
     */


//    public PrototypeNavigator(
//            EntityLivingDataProvider entity, WorldDataProvider world, Class<? extends PathNavigate> similarNavigatorClass
//    ) {
//        this(entity, world, similarNavigatorClass, null);
//    }

    public PrototypeNavigator(
            EntityLivingDataProvider entity, WorldDataProvider world, Class<? extends PathNavigate> similarNavigatorClass
    ) {
        super(entity.getActualEntity(), world.getActualWorldObj());
        this.world = world;
        this.entity = entity;
        this.setSimilarNavigatorClass(similarNavigatorClass);

        INavSerializerGetter serializerGetter = (INavSerializerGetter) entity.getActualEntity();
        addLinkToSerializer(serializerGetter.getSerializer());
    }

    private void addLinkToSerializer(INavigatorSerializer serializer) {
        /*
        Сохраняем ссылку на сериализатор. Применить данные из него можно будет потом,
        когда 'Entity#readEntityFromNBT()' заполнит его данными (до этого он будет пустым)
         */
        this.serializer = serializer;
    }


    /*
    Переопределение стандартных методов PathNavigate (включая затычки)
     */

    @Override
    public Path getPath() {
        return this.getCurrentPath();
    }

    @Override
    public boolean setPath(@Nullable Path pathentityIn, double speedIn) {
        return this.setPathTo(pathentityIn, speedIn);
    }

    @Override
    @Nullable
    public Path getPathToEntityLiving(Entity entityIn) {
        return this.findPathToEntity(entityIn);
    }

    @Override
    @Nullable
    public Path getPathToPos(BlockPos pos) {
        return this.findPathToPos(pos);
    }

    @Override
    public boolean tryMoveToXYZ(double x, double y, double z, double speedIn) {
//        return this.setPathTo(this.getPathToXYZ(x, y, z), speedIn);
        return this.tryMoveToPos(new BlockPos(x, y, z), speedIn);
    }

    @Override
    public boolean tryMoveToEntityLiving(Entity entityIn, double speedIn) {
        return this.tryMoveToEntity(entityIn, speedIn);
    }

    @Override
    protected PathFinder getPathFinder() {
        return null;
    }

    @Override
    @AsyncCallIsPossible
    protected Vec3d getEntityPosition() {
        return this.getEntityData().getEntityPosition();
    }

    @Override
    protected boolean canNavigate() {
        return this.canNavigate_Actual();
    }

    @Override
    protected boolean isDirectPathBetweenPoints(Vec3d posVec31, Vec3d posVec32, int sizeX, int sizeY, int sizeZ) {
        return this.isDirectPathBetweenPoints_Actual(posVec31, posVec32, sizeX, sizeY, sizeZ);
    }

    @Override
    public void onUpdateNavigation() {

    }


    /*
    Провести параллель между ванильными классами навигации и свойствами, которыми обладает Продвинутый Навигатор.
    Продвинутый Навигатор делает возможным любое движение, на которое способны ванильные навигаторы,
    за счет наличия разных Способов Движения. Но для большей ясности, ванильный класс остаётся как справка.
     */

    private Class<? extends PathNavigate> similarNavigatorClass;

    @Override
    public void setSimilarNavigatorClass(@Nonnull Class<? extends PathNavigate> navigatorClass) {
        this.similarNavigatorClass = navigatorClass;
    }

    @Nonnull
    @Override
    public Class<? extends PathNavigate> getSimilarNavigatorClass() {
        return this.similarNavigatorClass;
    }

    @Override
    public EntityLivingDataProvider getEntityData() {
        return this.entity;
    }

    @Override
    public WorldDataProvider getWorldData() {
        return this.world;
    }

    @Nullable
    @Override
    @AsyncCallIsPossible
    public Path getCurrentPath() {
        synchronized (this.currentPathMonitor) {
            return this.currentPath;
        }
    }

    @Nullable
    @Override
    public Path findPathToEntity(Entity entityIn) {
        return null;
    }

    @Nullable
    @Override
    public Path findPathToPos(BlockPos pos) {
        return null;
    }

    @Override
    public boolean tryMoveToEntity(Entity entityIn, double speed) {
        return false;
    }

    @Override
    public boolean tryMoveToPos(BlockPos pos, double speed) {
        return false;
    }

    @Override
    public boolean setPathTo(@Nullable Path pathIn, double speed) {
        return false;
    }

    @Override
    public void writePathToField(Path path) {

    }

    @Override
    public float getPathSearchRange_Actual() {
        return 0;
    }

    @Override
    public boolean canNavigate_Actual() {
        return false;
    }

    @Override
    public boolean isDirectPathBetweenPoints_Actual(Vec3d posVec31, Vec3d posVec32, int sizeX, int sizeY, int sizeZ, boolean directPathIfTooClose) {
        return false;
    }

    @Override
    public boolean isValidPathFromPointToPoint(Vec3d target, Vec3d pointToCheck) {
        return false;
    }

    /**
     * Сохранить данные навигатора в NBT
     */
    @Override
    public NBTTagCompound serializeNBT() {
        // TODO remove debug
        NBTTagCompound test = new NBTTagCompound();
//        test.setString("test", "YAAAAAAY");
        test.setLong("temp_debug_time", this.world.getActualWorldObj().getTotalWorldTime());
        return test;
    }

    private long tempDebug_WorldTime = 0;

    /**
     * Прочитать данные навигатора из NBT
     */
    @Override
    public void deserializeNBT(NBTTagCompound nbt) {
        // TODO
        // TODO remove debug
        this.tempDebug_WorldTime = nbt.getLong("temp_debug_time");
        System.err.println("Serialization debug: " + this.tempDebug_WorldTime);
    }

    /**
     * Обновить данные навигатора когда сущность его владелец меняет измерение.
     */
    @Override
    public void onDimensionChange(World newDimension) {
        // TODO
        // TODO remove debug
        this.world = WorldDataProvider.getProvider(newDimension);
        this.tempDebug_WorldTime = this.world.getActualWorldObj().getTotalWorldTime();
    }

//    @Override
//    public NBTTagCompound getSavedNBT() {
//        // Этот метод не используется для самого навигатора
//        return null;
//    }
}