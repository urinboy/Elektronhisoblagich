package uz.urinboydev.elektronhisoblagich.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ReadingDao {

    @Query("SELECT * FROM readings WHERE meterId = :meterId ORDER BY id ASC")
    List<ReadingEntity> getForMeterAscSync(long meterId);

    @Query("SELECT * FROM readings WHERE meterId = :meterId ORDER BY id DESC")
    List<ReadingEntity> getForMeterDescSync(long meterId);

    @Query("SELECT * FROM readings WHERE meterId = :meterId ORDER BY id DESC LIMIT 1")
    ReadingEntity getLastForMeterSync(long meterId);

    @Insert
    long insert(ReadingEntity reading);

    @Query("SELECT photoPath FROM readings WHERE meterId = :meterId AND photoPath IS NOT NULL")
    List<String> getPhotoPathsForMeterSync(long meterId);

    @Query("SELECT photoPath FROM readings WHERE photoPath IS NOT NULL")
    List<String> getAllPhotoPathsSync();

    @Query("DELETE FROM readings WHERE meterId = :meterId")
    void deleteForMeter(long meterId);

    @Query("DELETE FROM readings")
    void deleteAll();
}
