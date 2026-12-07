package uz.urinboydev.elektronhisoblagich.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ExperimentDao {

    @Query("SELECT * FROM experiment_records ORDER BY id DESC")
    List<ExperimentRecordEntity> getAllDescSync();

    @Query("SELECT * FROM experiment_records ORDER BY id ASC")
    List<ExperimentRecordEntity> getAllAscSync();

    @Query("SELECT * FROM experiment_records WHERE id = :id LIMIT 1")
    ExperimentRecordEntity getByIdSync(long id);

    @Query("SELECT COUNT(*) FROM experiment_records")
    int countSync();

    @Insert
    long insert(ExperimentRecordEntity record);

    @Query("DELETE FROM experiment_records WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM experiment_records")
    void deleteAll();
}
