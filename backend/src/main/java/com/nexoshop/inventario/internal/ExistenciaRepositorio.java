package com.nexoshop.inventario.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExistenciaRepositorio extends JpaRepository<Existencia, Long> {

    // Revisa y descuenta en un solo paso: devuelve 1 si alcanzaba, 0 si no
    @Modifying
    @Query("""
            UPDATE Existencia e SET e.unidades = e.unidades - :cantidad
            WHERE e.productoId = :id AND e.unidades >= :cantidad
            """)
    int descontarSiAlcanza(@Param("id") long productoId, @Param("cantidad") int cantidad);

    @Modifying
    @Query("UPDATE Existencia e SET e.unidades = e.unidades + :cantidad WHERE e.productoId = :id")
    int devolver(@Param("id") long productoId, @Param("cantidad") int cantidad);
}
