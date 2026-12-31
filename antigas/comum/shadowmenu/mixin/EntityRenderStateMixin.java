package shadowmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.text.Text;

import shadowmenu.base.HealthHolder;

/** Guarda a vida a mostrar por cima do nome. */
@Mixin(EntityRenderState.class)
abstract class EntityRenderStateMixin implements HealthHolder {
	@Unique
	private Text shadowmenu$health;

	@Override
	public Text shadowmenu$getHealth() {
		return this.shadowmenu$health;
	}

	@Override
	public void shadowmenu$setHealth(Text health) {
		this.shadowmenu$health = health;
	}
}
