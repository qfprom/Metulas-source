package o;

// Not in the original: throws a caught error on without declaring it, as the original bytecode does.
public final class Rethrow {
    public static RuntimeException of(Throwable error) {
        return Rethrow.<RuntimeException>cast(error);
    }

    @SuppressWarnings("unchecked")
    private static <KIND extends Throwable> KIND cast(Throwable error) throws KIND {
        throw (KIND) error;
    }
}
