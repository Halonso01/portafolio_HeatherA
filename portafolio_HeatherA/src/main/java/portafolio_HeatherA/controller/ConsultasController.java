

package portafolio_HeatherA.controller;

import portafolio_HeatherA.domain.Producto;
import portafolio_HeatherA.service.ProductoService;
import portafolio_HeatherA.service.CategoriaService;
import portafolio_HeatherA.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/consultas")
public class ConsultasController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final ProductoRepository productoRepository;

    public ConsultasController(ProductoService productoService,
                               CategoriaService categoriaService,
                               ProductoRepository productoRepository) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
        this.productoRepository = productoRepository;
    }

    @GetMapping("/listado/{idCategoria}")
    public String listadoCategoria(@PathVariable Integer idCategoria, Model model) {

        var productos = productoService.getProductosPorCategoria(idCategoria);
        var categorias = categoriaService.getCategorias(true);

        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categorias);
        model.addAttribute("idCategoriaActual", idCategoria);

        return "index";
    }

    @GetMapping("/listado")
    public String listadoConsultas(
            @RequestParam(name = "precioInferior", required = false) BigDecimal precioInferior,
            @RequestParam(name = "precioSuperior", required = false) BigDecimal precioSuperior,
            @RequestParam(name = "tipo", required = false) String tipo,
            Model model) {

        System.out.println("========== PRUEBA DE CONSULTAS ==========");
        System.out.println("Precio inferior: " + precioInferior);
        System.out.println("Precio superior: " + precioSuperior);
        System.out.println("Tipo: " + tipo);

        List<Producto> resultados = Collections.emptyList();

        if (precioInferior != null && precioSuperior != null
                && tipo != null && precioInferior.compareTo(precioSuperior) <= 0) {

            if (tipo.equals("derivadas")) {
                resultados = productoRepository.findByPrecioBetweenAndActivoTrue(
                        precioInferior, precioSuperior);
            }

            if (tipo.equals("jpql")) {
                resultados = productoRepository.consultarJPQL(
                        precioInferior, precioSuperior);
            }

            if (tipo.equals("sql")) {
                resultados = productoRepository.consultarSQL(
                        precioInferior, precioSuperior);
            }
        }

        System.out.println("PRODUCTOS ENCONTRADOS: " + resultados.size());
        System.out.println("========================================");

        model.addAttribute("resultados", resultados);
        model.addAttribute("precioInferior", precioInferior);
        model.addAttribute("precioSuperior", precioSuperior);
        model.addAttribute("tipoConsulta", tipo);

        return "consultas/listado.consultas";
    }
}
