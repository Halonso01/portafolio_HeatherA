
package portafolio_HeatherA.controller;

import portafolio_HeatherA.service.ProductoService;
import portafolio_HeatherA.service.CategoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/consultas")
public class ConsultasController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    public ConsultasController(ProductoService productoService,
                               CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/listado/{idCategoria}")
    public String listado(@PathVariable Integer idCategoria, Model model) {

        var productos = productoService.getProductosPorCategoria(idCategoria);
        var categorias = categoriaService.getCategorias(true);

        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categorias);
        model.addAttribute("idCategoriaActual", idCategoria);

        return "index";
    }
}
