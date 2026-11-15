package com.min01.unleashed.api.client;

import java.util.ArrayList;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

//https://github.com/Polarice3/Goety-2/blob/1.20/src/main/java/com/Polarice3/Goety/utils/TrailEffect.java
public class TrailEffect
{
	private static final int MAX_CAPACITY = 64;

	private final ArrayList<TrailPoint> points = new ArrayList<>();
	public final ArrayList<TrailPoint> renderPoints = new ArrayList<>();
	private float width;
	private float oldLength;
	private float length;

	public float getWidth()
	{
		return this.width;
	}

	public float getLength()
	{
		return this.length;
	}
	
	public void setWidth(float width)
	{
		this.width = width;
	}

	public void setLength(float length)
	{
		this.length = length;
	}

	public TrailEffect(float width, float length)
	{
		this.width = width;
		this.length = length;
	}

	public void update(TrailPoint point)
	{
		if(this.points.isEmpty() || this.points.get(0).pos().distanceTo(point.pos()) > 0.01)
		{
			this.points.add(0, point);
		}
		if(this.points.size() > MAX_CAPACITY)
		{
			this.points.remove(this.points.size() - 1);
		}
	}

	public void update(Vec3 pos)
	{
		this.oldLength = this.length;
		this.update(new TrailPoint(pos, 1));
	}

	public void prepareRender(Vec3 pos, float partialTicks)
	{
		this.renderPoints.clear();
		this.renderPoints.addAll(this.points);
		this.prepare(new TrailPoint(pos), partialTicks);
	}

	private void prepare(TrailPoint point, float partialTicks)
	{
		ArrayList<TrailPoint> modified = new ArrayList<>();
		this.renderPoints.add(0, point);
		float totalLength = 0;
		float renderLength = Mth.lerp(partialTicks, this.oldLength, this.length);
		for(int i = 0; i < this.renderPoints.size() - 1; i++)
		{
			TrailPoint from = this.renderPoints.get(i);
			TrailPoint to = this.renderPoints.get(i + 1);
			float distance = (float) from.pos().distanceTo(to.pos());
			totalLength += distance;
			if(totalLength > renderLength)
			{
				this.renderPoints.set(i + 1, this.interpolateTrailPoint((totalLength - renderLength) / distance, to, from));
				modified.addAll(this.renderPoints.subList(0, i + 2));
				totalLength = renderLength;
				break;
			}
		}
		if(!modified.isEmpty())
		{
			this.renderPoints.clear();
			this.renderPoints.addAll(modified);
		}
		float currentLength = 0;
		for(int i = 0; i < this.renderPoints.size() - 1; i++)
		{
			TrailPoint from = this.renderPoints.get(i);
			TrailPoint to = this.renderPoints.get(i + 1);
			float distance = (float) from.pos().distanceTo(to.pos());
			this.renderPoints.set(i, this.renderPoints.get(i).withProgressFactor((totalLength - currentLength) / renderLength));
			currentLength += distance;
		}
		if(this.renderPoints.size() > 1)
		{
			this.renderPoints.set(this.renderPoints.size() - 1, this.renderPoints.get(this.renderPoints.size() - 1).withProgressFactor(0));
		}
	}

	private TrailPoint interpolateTrailPoint(float progress, TrailPoint first, TrailPoint second)
	{
		return new TrailPoint(lerp(progress, first.pos(), second.pos()));
	}

	public static Vec3 lerp(float progress, Vec3 start, Vec3 end)
	{
		return new Vec3(Mth.lerp(progress, start.x(), end.x()), Mth.lerp(progress, start.y(), end.y()), Mth.lerp(progress, start.z(), end.z()));
	}

	@FunctionalInterface
	public interface TrailOffsetFunction
	{
		TrailOffsetFunction FACE_CAMERA = (look, camXRot, camYRot, tangent) -> tangent.cross(look);
		TrailOffsetFunction Z_ROT = (look, camXRot, camYRot, tangent) -> new Vec3(0, 1, 0).zRot(camXRot * -Mth.DEG_TO_RAD);

		Vec3 calculateTrailOffset(Vec3 look, float camXRot, float camYRot, Vec3 tangent);
	}

	public record TrailPoint(Vec3 pos, float progressFactor)
	{
		public TrailPoint(Vec3 pos)
		{
			this(pos, 1);
		}

		public TrailPoint withProgressFactor(float progress)
		{
			return new TrailPoint(pos(), progress);
		}
	}
}