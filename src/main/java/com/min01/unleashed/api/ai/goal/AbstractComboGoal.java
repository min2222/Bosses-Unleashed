package com.min01.unleashed.api.ai.goal;

import com.min01.unleashed.api.entity.animatable.IAnimatable;
import com.min01.unleashed.api.misc.Combo;

import net.minecraft.world.entity.Mob;

public abstract class AbstractComboGoal<T extends Mob & IAnimatable> extends AbstractForceTriggerableGoal<T>
{
	protected final Combo<T> combo;
	
	public AbstractComboGoal(T mob, Combo<T> combo)
	{
		super(mob);
		this.combo = combo;
	}
	
	@Override
	public void stop()
	{
		super.stop();
		this.combo.combo(this.mob, this);
	}
	
	public Combo<T> getCombo()
	{
		return this.combo;
	}
}
