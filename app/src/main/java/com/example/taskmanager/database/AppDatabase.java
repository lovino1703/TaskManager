package com.example.taskmanager.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.taskmanager.model.Category;
import com.example.taskmanager.model.SubTask;
import com.example.taskmanager.model.Task;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Task.class, Category.class, SubTask.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract TaskDao taskDao();
    public abstract CategoryDao categoryDao();
    public abstract SubTaskDao subTaskDao();

    private static volatile AppDatabase INSTANCE;

    // Thread pool for database operations
    public static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(4);

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "task_manager_db"
                            )
                            .addCallback(sRoomDatabaseCallback)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Callback to prepopulate default categories on first launch.
     */
    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseExecutor.execute(() -> {
                CategoryDao categoryDao = INSTANCE.categoryDao();

                categoryDao.insert(new Category("Học tập", "#4CAF50", "📚"));
                categoryDao.insert(new Category("Việc nhà", "#FF9800", "🏠"));
                categoryDao.insert(new Category("Công việc", "#2196F3", "💼"));
                categoryDao.insert(new Category("Cá nhân", "#9C27B0", "👤"));
                categoryDao.insert(new Category("Sức khỏe", "#F44336", "❤️"));
                categoryDao.insert(new Category("Mua sắm", "#00BCD4", "🛒"));
            });
        }
    };
}
