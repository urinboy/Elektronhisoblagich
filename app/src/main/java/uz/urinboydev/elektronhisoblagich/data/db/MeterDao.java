package uz.urinboydev.elektronhisoblagich.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MeterDao {

    @Query("SELECT * FROM meters ORDER BY id ASC")
    List<MeterEntity> getAllSync();

    @Query("SELECT * FROM meters WHERE id = :id LIMIT 1")
    MeterEntity getByIdSync(long id);

    @Query("SELECT DISTINCT groupName FROM meters WHERE groupName != '' ORDER BY groupName ASC")
    List<String> getDistinctGroupsSync();

    @Query("SELECT COUNT(*) FROM meters")
    int countSync();

    @Insert
    long insert(MeterEntity meter);

    @Update
    void update(MeterEntity meter);

    @Query("DELETE FROM meters WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM meters")
    void deleteAll();
}
