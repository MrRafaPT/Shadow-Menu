package shadowmenu.client;

import net.minecraft.util.math.MathHelper;

/** Uma cor escolhida no menu; enquanto não for personalizada, fica a original. */
public final class ColorSetting {
	public boolean custom;
	public float hue = 0.72f;
	public float saturation = 0.65f;
	public float brightness = 1.0f;

	public int color(int original) {
		return this.custom ? this.picked() : original;
	}

	public int picked() {
		return 0xFF000000 | MathHelper.hsvToRgb(Math.min(this.hue, 0.9999f), this.saturation, this.brightness);
	}

	public void set(float hue, float saturation, float brightness) {
		this.hue = hue;
		this.saturation = saturation;
		this.brightness = brightness;
		this.custom = true;
	}

	void clamp() {
		this.hue = Math.clamp(this.hue, 0.0f, 1.0f);
		this.saturation = Math.clamp(this.saturation, 0.0f, 1.0f);
		this.brightness = Math.clamp(this.brightness, 0.0f, 1.0f);
	}
}
