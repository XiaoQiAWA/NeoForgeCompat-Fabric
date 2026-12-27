package cn.neoforged.fml.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**  NeoForge 兼容层：反射辅助。26.4 无混淆，直接按名称查找。 */
public final class ObfuscationReflectionHelper {
  private ObfuscationReflectionHelper() {
  }

  public static Field findField(Class<?> clazz, String name, Class<?>... fieldTypes) {
    Class<?> current = clazz;
    while (current != null) {
      try {
        Field field = current.getDeclaredField(name);
        field.setAccessible(true);
        return field;
      } catch (NoSuchFieldException ignored) {
        current = current.getSuperclass();
      }
    }
    throw new RuntimeException("Unable to find field " + name + " in " + clazz);
  }

  public static Method findMethod(Class<?> clazz, String name, Class<?>... methodTypes) {
    Class<?> current = clazz;
    while (current != null) {
      try {
        Method method = current.getDeclaredMethod(name, methodTypes);
        method.setAccessible(true);
        return method;
      } catch (NoSuchMethodException ignored) {
        current = current.getSuperclass();
      }
    }
    throw new RuntimeException("Unable to find method " + name + " in " + clazz);
  }

  @SuppressWarnings("unchecked")
  public static <T, E> T getPrivateValue(Class<? super E> clazz, E instance, String name) {
    try {
      return (T) findField(clazz, name).get(instance);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }

  @SuppressWarnings("unchecked")
  public static <T, E> T getPrivateValue(Class<? super E> clazz, String name) {
    try {
      return (T) findField(clazz, name).get(null);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }

  public static <T, E> void setPrivateValue(Class<? super T> clazz, T instance, String name, E value) {
    try {
      findField(clazz, name).set(instance, value);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }
}
