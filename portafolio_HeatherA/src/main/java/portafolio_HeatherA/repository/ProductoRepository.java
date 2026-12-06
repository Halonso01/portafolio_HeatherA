
package portafolio_HeatherA.repository;

import portafolio_HeatherA.domain.Producto;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // Productos activos
    List<Producto> findByActivoTrue();

    // Productos activos por categoria
    List<Producto> findByCategoria_IdCategoriaAndActivoTrue(Integer idCategoria);

    // CONSULTA DERIVADA
    List<Producto> findByPrecioBetweenAndActivoTrue(
            BigDecimal precioInferior,
            BigDecimal precioSuperior
    );

    // CONSULTA JPQL
    @Query("SELECT p FROM Producto p WHERE p.precio >= :inferior AND p.precio <= :superior AND p.activo = true")
    List<Producto> consultarJPQL(
            @Param("inferior") BigDecimal precioInferior,
            @Param("superior") BigDecimal precioSuperior
    );

    // CONSULTA SQL NATIVA
    @Query(value = "SELECT * FROM producto WHERE precio BETWEEN :inferior AND :superior AND activo = 1",
            nativeQuery = true)
    List<Producto> consultarSQL(
            @Param("inferior") BigDecimal precioInferior,
            @Param("superior") BigDecimal precioSuperior
    );
}
