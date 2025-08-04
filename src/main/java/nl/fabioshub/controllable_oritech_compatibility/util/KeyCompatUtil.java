package nl.fabioshub.controllable_oritech_compatibility.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

public class KeyCompatUtil {
    
    /**
     * Checks controller input only (no keyboard input) for the given KeyBinding
     * @param keyBinding The KeyBinding to check
     * @return true if the controller button is pressed
     */
    public static boolean isControllerButtonPressed(KeyBinding keyBinding) {
        // Try to access Controllable's controller input
        try {
            // Get Controllable's main class
            Class<?> controllableClass = Class.forName("com.mrcrayfish.controllable.Controllable");
            
            // Get the controller instance
            java.lang.reflect.Method getControllerMethod = controllableClass.getMethod("getController");
            Object controller = getControllerMethod.invoke(null);
            
            if (controller != null) {
                // Check if controller is being used
                java.lang.reflect.Method isBeingUsedMethod = controller.getClass().getMethod("isBeingUsed");
                boolean isControllerActive = (Boolean) isBeingUsedMethod.invoke(controller);
                
                if (isControllerActive) {
                    // Try to get Controllable's binding manager
                    try {
                        Class<?> bindingRegistryClass = Class.forName("com.mrcrayfish.controllable.client.binding.BindingRegistry");
                        java.lang.reflect.Method getBindingMethod = bindingRegistryClass.getMethod("getBinding", KeyBinding.class);
                        Object binding = getBindingMethod.invoke(null, keyBinding);
                        
                        if (binding != null) {
                            // Check if this controller binding is pressed
                            java.lang.reflect.Method isDownMethod = binding.getClass().getMethod("isButtonDown");
                            boolean isPressed = (Boolean) isDownMethod.invoke(binding);
                            return isPressed;
                        }
                    } catch (Exception bindingException) {
                        // BindingRegistry approach failed, try ButtonBindings approach
                    }
                    
                    var client = MinecraftClient.getInstance();
                    
                    // Try to get Controllable's ButtonBindings to map keybindings to controller buttons
                    Class<?> buttonBindingsClass = Class.forName("com.mrcrayfish.controllable.client.binding.ButtonBindings");
                    String fieldName = null;
                    
                    // Map common keybindings to their controller equivalents
                    if (keyBinding == client.options.jumpKey) {
                        fieldName = "JUMP"; // Try JUMP first, fallback to direct button check
                    } else if (keyBinding == client.options.forwardKey) {
                        fieldName = "WALK_FORWARDS";
                    } else if (keyBinding == client.options.backKey) {
                        fieldName = "WALK_BACKWARDS";
                    } else if (keyBinding == client.options.leftKey) {
                        fieldName = "STRAFE_LEFT";
                    } else if (keyBinding == client.options.rightKey) {
                        fieldName = "STRAFE_RIGHT";
                    } else if (keyBinding == client.options.sneakKey) {
                        fieldName = "SNEAK";
                    } else if (keyBinding == client.options.sprintKey) {
                        fieldName = "SPRINT";
                    }
                    
                    if (fieldName != null) {
                        try {
                            // Get the button binding field
                            java.lang.reflect.Field buttonBindingField = buttonBindingsClass.getField(fieldName);
                            Object buttonBinding = buttonBindingField.get(null);
                            
                            // Check if the button is pressed
                            java.lang.reflect.Method isButtonDownMethod = buttonBinding.getClass().getMethod("isButtonDown");
                            boolean isPressed = (Boolean) isButtonDownMethod.invoke(buttonBinding);
                            return isPressed;
                        } catch (NoSuchFieldException e) {
                            // This binding doesn't exist in ButtonBindings, fall back to direct button check
                        }
                    }
                    
                    // Fallback: If we can't find a specific binding, try common controller buttons
                    // This handles cases where keys are remapped or don't have direct controller equivalents
                    if (keyBinding == client.options.jumpKey) {
                        // For jump, try A button (0) as fallback
                        java.lang.reflect.Method isButtonPressedMethod = controller.getClass().getMethod("isButtonPressed", int.class);
                        boolean aButtonPressed = (Boolean) isButtonPressedMethod.invoke(controller, 0);
                        return aButtonPressed;
                    }
                    
                    // For any other keybinding that we don't specifically handle,
                    // we could potentially check all controller buttons, but that might be too broad
                    // Instead, let's just return false for unmapped bindings
                }
            }
        } catch (Exception e) {
            // Controllable API access failed, no controller input
        }
        
        return false;
    }
}