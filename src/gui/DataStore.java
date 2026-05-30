package gui;

import model.Event;
import model.Task;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/** Singleton data store. Persists to schedule.dat via Java serialization. */
public class DataStore implements Serializable {
    private static final long   serialVersionUID = 1L;
    private static final String SAVE_FILE        = "schedule.dat";

    private static DataStore instance;

    private List<Event> events = new ArrayList<>();
    private List<Task>  tasks  = new ArrayList<>();

    private DataStore() {}

    public static DataStore getInstance() {
        if (instance == null) instance = load();
        return instance;
    }

    public List<Event> getEvents() { return events; }
    public List<Task>  getTasks()  { return tasks; }

    public void addEvent(Event e)    { events.add(e); }
    public void addTask(Task t)      { tasks.add(t); }
    public void removeEvent(Event e) { events.remove(e); }
    public void removeTask(Task t)   { tasks.remove(t); }

    public void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(this);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static DataStore load() {
        File f = new File(SAVE_FILE);
        if (f.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
                return (DataStore) ois.readObject();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        return new DataStore();
    }
}
