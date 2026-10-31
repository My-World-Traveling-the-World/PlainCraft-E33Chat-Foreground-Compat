package local.plaincrafte33foreground.mixin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   targets = {"com.niuqu.chatbubble.ChatBubbleScreen"},
   remap = false
)
abstract class E33ChatForegroundMixin {
   private static final String VANILLA_BUTTON_CLASS = "net.minecraft.class_4185";
   private static final Map<Class<?>, Method> RENDER_METHODS = new ConcurrentHashMap<>();

   @Redirect(
      method = {"method_25394(Lnet/minecraft/class_332;IIF)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_4068;method_25394(Lnet/minecraft/class_332;IIF)V",
         remap = false
      ),
      remap = false
   )
   private void plaincraft$renderOnlyE33ChatControls(@Coerce Object var1, @Coerce Object var2, int var3, int var4, float var5) {
      if (!var1.getClass().getName().equals("net.minecraft.class_4185")) {
         try {
            Method var6 = RENDER_METHODS.computeIfAbsent(var1.getClass(), E33ChatForegroundMixin::plaincraft$findRenderMethod);
            var6.invoke(var1, var2, var3, var4, var5);
         } catch (InvocationTargetException | IllegalAccessException var7) {
            throw new RuntimeException("Failed to render an E33Chat control", var7);
         }
      }
   }

   private static Method plaincraft$findRenderMethod(Class<?> var0) {
      for (Method var4 : var0.getMethods()) {
         if (var4.getName().equals("method_25394") && var4.getParameterCount() == 4) {
            var4.setAccessible(true);
            return var4;
         }
      }

      throw new IllegalStateException("Missing render method on " + var0.getName());
   }
}
