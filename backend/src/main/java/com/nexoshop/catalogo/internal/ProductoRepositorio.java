package com.nexoshop.catalogo.internal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepositorio extends JpaRepository<Producto, Long> {

    // D5: sin distinguir mayúsculas ni tildes. El texto va como parámetro, nunca pegado en la consulta.
    @Query(value = """
            SELECT * FROM producto
            WHERE unaccent(nombre) ILIKE '%' || unaccent(:texto) || '%'
            ORDER BY nombre
            """, nativeQuery = true)
    List<Producto> buscarPorNombre(@Param("texto") String texto);
}
