package sakaytayo.repo;

import java.util.List;
import java.util.Optional;

/**
 * ABSTRACTION + INHERITANCE: the shared find / add / save work is written once here.
 * Each child only says which list it manages and how to read an item's id.
 */
public abstract class Repository<T> {
    protected final Database db = Database.get();

    protected abstract List<T> items();
    protected abstract String idOf(T item);

    public List<T> all() { return items(); }

    public Optional<T> find(String id) {
        return items().stream().filter(item -> idOf(item).equals(id)).findFirst();
    }

    public void add(T item) {
        items().add(item);
        db.save();
    }

    public void save() { db.save(); }
}
