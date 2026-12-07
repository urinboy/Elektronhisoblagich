package uz.urinboydev.elektronhisoblagich.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TariffDao {

    @Query("SELECT * FROM tariffs")
    List<TariffEntity> getAllSync();

    @Query("SELECT * FROM tariffs WHERE meterType = :meterType LIMIT 1")
    TariffEntity getByTypeSync(String meterType);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(TariffEntity tariff);

    @Query("DELETE FROM tariffs")
    void deleteAll();
}
