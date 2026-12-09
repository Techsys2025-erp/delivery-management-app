package uae.synergia.delivery_techsys.data.local.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import uae.synergia.delivery_techsys.data.local.database.Dao.ActivityLogDao;
import uae.synergia.delivery_techsys.data.local.database.Dao.CollectionDao;
import uae.synergia.delivery_techsys.data.local.database.Dao.CustomerDao;
import uae.synergia.delivery_techsys.data.local.database.Dao.DeliveryDao;
import uae.synergia.delivery_techsys.data.local.database.Dao.UserDao;
import uae.synergia.delivery_techsys.data.local.database.Entity.ActivityLog;
import uae.synergia.delivery_techsys.data.local.database.Entity.Collection;
import uae.synergia.delivery_techsys.data.local.database.Entity.CustomerInfo;
import uae.synergia.delivery_techsys.data.local.database.Entity.Delivery;
import uae.synergia.delivery_techsys.data.local.database.Entity.UserInfo;

@Database(entities = {Delivery.class, Collection.class, CustomerInfo.class, UserInfo.class, ActivityLog.class}, version = 11, exportSchema = true)
public abstract class MyDB extends RoomDatabase {
    private static final String DATABASE_NAME = "Delivery.db";

    private static volatile MyDB INSTANCE;

    public abstract DeliveryDao deliveryDao();
    public abstract CollectionDao collectionDao();
    public abstract CustomerDao customerDao();
    public abstract UserDao userDao();
    public abstract ActivityLogDao activityLogDao();

    static final Migration MIGRATION_10_11 = new Migration(10, 11) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `activity_log` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`timestamp` TEXT, " +
                    "`action_type` TEXT, " +
                    "`doc_number` TEXT, " +
                    "`customer_name` TEXT, " +
                    "`user_name` TEXT, " +
                    "`status` TEXT, " +
                    "`message` TEXT)");
        }
    };

    public static MyDB getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (MyDB.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            MyDB.class, DATABASE_NAME)
                            .allowMainThreadQueries()
                            .addMigrations(MIGRATION_10_11)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private final static Callback roomDatabaseCallback =
            new Callback() {
                @Override
                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                    super.onOpen(db);
                }
            };
}
