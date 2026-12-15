package dev.opalcompat.render;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;


public final class LevelCapture {

	private static final Matrix4f MODEL_VIEW = new Matrix4f();
	private static final Matrix4f PROJECTION = new Matrix4f();
	private static final Matrix4f CLEAN_PROJECTION = new Matrix4f();
	private static final Matrix4f BOB = new Matrix4f();
	private static boolean cleanHeld;

	private LevelCapture() {
	}


	public static void clean(Matrix4fc projection) {
		CLEAN_PROJECTION.set(projection);
		cleanHeld = true;
	}

	public static void capture(Matrix4fc modelView, Matrix4fc projection) {
		MODEL_VIEW.set(modelView);
		PROJECTION.set(projection);

		if (!cleanHeld) CLEAN_PROJECTION.set(projection);
		cleanHeld = false;
		if (CLEAN_PROJECTION.equals(projection)) {
			BOB.identity();
		} else {
			CLEAN_PROJECTION.invert(BOB).mul(projection);

			BOB.m03(0.0F).m13(0.0F).m23(0.0F).m33(1.0F);
		}
	}


	public static Matrix4fc bob() {
		return BOB;
	}

	public static Matrix4fc cleanProjection() {
		return CLEAN_PROJECTION;
	}

	public static Matrix4fc modelView() {
		return MODEL_VIEW;
	}

	public static Matrix4fc projection() {
		return PROJECTION;
	}


	public static Matrix4f glToReversed(Matrix4fc gl, Matrix4f dest) {
		float m02 = (gl.m03() - gl.m02()) * 0.5F;
		float m12 = (gl.m13() - gl.m12()) * 0.5F;
		float m22 = (gl.m23() - gl.m22()) * 0.5F;
		float m32 = (gl.m33() - gl.m32()) * 0.5F;
		dest.set(gl);
		dest.m02(m02);
		dest.m12(m12);
		dest.m22(m22);
		dest.m32(m32);
		return dest;
	}
}
