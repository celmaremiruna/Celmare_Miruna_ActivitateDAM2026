package ro.ase.dam.laborator4;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MasinaDAO {

    @Insert
    void insertMasina(Masina masina);

    @Query("SELECT * FROM Masina")
    List<Masina> getAllMasini();

    @Query("SELECT * FROM Masina WHERE combustibil = :combustibil")
    List<Masina> getByCombustibil(String combustibil);

    @Update
    void updateMasina(Masina masina);

    @Delete
    void deleteMasina(Masina masina);


    @Query("SELECT COUNT(*) FROM Masina")
    int countMasini();
}
