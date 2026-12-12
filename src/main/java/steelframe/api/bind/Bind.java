package steelframe.api.bind;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A live value a widget shows and may change: read every frame, written when the player changes it. Bind a widget to
 * the data of a menu or of the mod, so the screen never needs "update the widget" code.
 *
 * @param <T> the type of the value
 */
public interface Bind<T> {

    /** The current value. */
    T get();

    /** Sets the value; a read-only binding ignores it. */
    void set(T value);

    /** A binding from a getter and a setter. */
    static <T> Bind<T> of(Supplier<T> getter, Consumer<T> setter) {
        return new Bind<>() {
            @Override
            public T get() {
                return getter.get();
            }

            @Override
            public void set(T value) {
                setter.accept(value);
            }
        };
    }

    /** A read-only binding. */
    static <T> Bind<T> of(Supplier<T> getter) {
        return of(getter, value -> { });
    }

    /** A value held by the binding itself, for samples and screen-local state. */
    static <T> Bind<T> holder(T initial) {
        return new Bind<>() {
            private T value = initial;

            @Override
            public T get() {
                return value;
            }

            @Override
            public void set(T value) {
                this.value = value;
            }
        };
    }
}
