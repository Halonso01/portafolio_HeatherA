
package portafolio_HeatherA.repository;

import portafolio_HeatherA.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByActivoTrue();

    List<Producto> findByCategoria_IdCategoriaAndActivoTrue(Integer idCategoria);
}
