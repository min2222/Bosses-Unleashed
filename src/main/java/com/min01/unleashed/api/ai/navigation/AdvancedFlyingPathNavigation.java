package com.min01.unleashed.api.ai.navigation;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

public class AdvancedFlyingPathNavigation extends FlyingPathNavigation
{
    public float distanceModifier = 0.5F;
    
    public AdvancedFlyingPathNavigation(Mob entity, Level world) 
    {
        super(entity, world);
    }
    
    public AdvancedFlyingPathNavigation(Mob entity, Level world, float distanceModifier) 
    {
        super(entity, world);
        this.distanceModifier = distanceModifier;
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes)
    {
        this.nodeEvaluator = new FlyNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new AdvancedPathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    @Override
    protected void followThePath() 
    {
        Vec3 entityPos = this.getTempMobPos();
        AdvancedPathNavigation.followThePath(this.mob, this.nodeEvaluator, this.path, entityPos, PathComputationType.AIR, this.distanceModifier);
        this.doStuckDetection(entityPos);
    }
}