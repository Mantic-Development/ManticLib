package me.fullpage.manticlib.utils;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Scheduling that works on Folia as well as Spigot and Paper. Folia has no main thread: work that touches an entity
 * belongs on that entity's scheduler, other server work on the global region scheduler. Folia's API is reached through
 * reflection because the library is built against Spigot.
 */
public final class Schedulers {

    private static final boolean FOLIA = exists("io.papermc.paper.threadedregions.RegionizedServer");
    private static final String PACKAGE = "io.papermc.paper.threadedregions.scheduler.";

    private Schedulers() {
    }

    private static boolean exists(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (ClassNotFoundException missing) {
            return false;
        }
    }

    public static boolean isFolia() {
        return FOLIA;
    }

    /**
     * Whether the current thread may change this entity right now.
     */
    public static boolean owns(Entity entity) {
        if (!FOLIA) {
            return Bukkit.isPrimaryThread();
        }
        try {
            return (Boolean) Bukkit.class.getMethod("isOwnedByCurrentRegion", Entity.class).invoke(null, entity);
        } catch (ReflectiveOperationException broken) {
            throw new IllegalStateException(broken);
        }
    }

    /**
     * On the main thread, or on Folia's global region.
     */
    public static void run(Plugin plugin, Runnable task) {
        if (!FOLIA) {
            Bukkit.getScheduler().runTask(plugin, task);
            return;
        }
        global("run", new Class<?>[]{Plugin.class, Consumer.class}, plugin, consumer(task));
    }

    public static void later(Plugin plugin, Runnable task, long ticks) {
        if (!FOLIA) {
            Bukkit.getScheduler().runTaskLater(plugin, task, ticks);
            return;
        }
        global("runDelayed", new Class<?>[]{Plugin.class, Consumer.class, long.class}, plugin, consumer(task),
                Math.max(1L, ticks));
    }

    /**
     * Repeats on the main thread or global region. Run the returned value to stop it.
     */
    public static Runnable timer(Plugin plugin, Runnable task, long delay, long period) {
        if (!FOLIA) {
            org.bukkit.scheduler.BukkitTask running = Bukkit.getScheduler().runTaskTimer(plugin, task, delay, period);
            return running::cancel;
        }
        Object running = global("runAtFixedRate", new Class<?>[]{Plugin.class, Consumer.class, long.class, long.class},
                plugin, consumer(task), Math.max(1L, delay), Math.max(1L, period));
        return () -> call("ScheduledTask", running, "cancel", new Class<?>[0]);
    }

    /**
     * On the thread that owns the entity. Does nothing if the entity is gone by then.
     */
    public static void run(Plugin plugin, Entity entity, Runnable task) {
        if (!FOLIA) {
            Bukkit.getScheduler().runTask(plugin, task);
            return;
        }
        call("EntityScheduler", scheduler(entity), "run", new Class<?>[]{Plugin.class, Consumer.class, Runnable.class},
                plugin, consumer(task), null);
    }

    public static void later(Plugin plugin, Entity entity, Runnable task, long ticks) {
        if (!FOLIA) {
            Bukkit.getScheduler().runTaskLater(plugin, task, ticks);
            return;
        }
        call("EntityScheduler", scheduler(entity), "runDelayed",
                new Class<?>[]{Plugin.class, Consumer.class, Runnable.class, long.class}, plugin, consumer(task), null,
                Math.max(1L, ticks));
    }

    public static void async(Plugin plugin, Runnable task) {
        if (!FOLIA) {
            Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
            return;
        }
        asynchronous("runNow", new Class<?>[]{Plugin.class, Consumer.class}, plugin, consumer(task));
    }

    public static void asyncLater(Plugin plugin, Runnable task, long ticks) {
        if (!FOLIA) {
            Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, task, ticks);
            return;
        }
        asynchronous("runDelayed", new Class<?>[]{Plugin.class, Consumer.class, long.class, TimeUnit.class}, plugin,
                consumer(task), Math.max(1L, ticks) * 50L, TimeUnit.MILLISECONDS);
    }

    public static void asyncTimer(Plugin plugin, Runnable task, long delay, long period) {
        if (!FOLIA) {
            Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, task, delay, period);
            return;
        }
        asynchronous("runAtFixedRate",
                new Class<?>[]{Plugin.class, Consumer.class, long.class, long.class, TimeUnit.class}, plugin,
                consumer(task), Math.max(1L, delay) * 50L, Math.max(1L, period) * 50L, TimeUnit.MILLISECONDS);
    }

    public static void cancelAll(Plugin plugin) {
        if (!FOLIA) {
            Bukkit.getScheduler().cancelTasks(plugin);
            return;
        }
        global("cancelTasks", new Class<?>[]{Plugin.class}, plugin);
        asynchronous("cancelTasks", new Class<?>[]{Plugin.class}, plugin);
    }

    private static Consumer<Object> consumer(Runnable task) {
        return ignored -> task.run();
    }

    private static Object scheduler(Entity entity) {
        try {
            return Entity.class.getMethod("getScheduler").invoke(entity);
        } catch (ReflectiveOperationException broken) {
            throw new IllegalStateException(broken);
        }
    }

    private static Object global(String method, Class<?>[] types, Object... arguments) {
        return server("getGlobalRegionScheduler", "GlobalRegionScheduler", method, types, arguments);
    }

    private static Object asynchronous(String method, Class<?>[] types, Object... arguments) {
        return server("getAsyncScheduler", "AsyncScheduler", method, types, arguments);
    }

    private static Object server(String getter, String type, String method, Class<?>[] types, Object[] arguments) {
        try {
            return call(type, Bukkit.class.getMethod(getter).invoke(null), method, types, arguments);
        } catch (ReflectiveOperationException broken) {
            throw new IllegalStateException(broken);
        }
    }

    private static Object call(String type, Object target, String method, Class<?>[] types, Object... arguments) {
        try {
            // looked up on the public interface: the implementation class may not be accessible
            Method found = Class.forName(PACKAGE + type).getMethod(method, types);
            return found.invoke(target, arguments);
        } catch (InvocationTargetException failure) {
            Throwable cause = failure.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            throw new IllegalStateException(cause);
        } catch (ReflectiveOperationException broken) {
            throw new IllegalStateException(broken);
        }
    }
}
