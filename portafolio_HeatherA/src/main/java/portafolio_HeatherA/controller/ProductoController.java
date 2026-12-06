
package portafolio_HeatherA.controller;

import portafolio_HeatherA.domain.Producto;
import portafolio_HeatherA.domain.Categoria;
import portafolio_HeatherA.service.ProductoService;
import portafolio_HeatherA.service.CategoriaService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/producto")
public class ProductoController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final MessageSource messageSource;

    public ProductoController(ProductoService productoService,
                              CategoriaService categoriaService,
                              MessageSource messageSource) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var productos = productoService.getProductos(false);

        model.addAttribute("productos", productos);
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("producto", new Producto());

        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);

        return "producto/listado.producto";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Producto producto,
                          RedirectAttributes redirectAttributes) {

        if (producto.getCategoria() == null
                || producto.getCategoria().getIdCategoria() == null) {

            redirectAttributes.addFlashAttribute("error",
                    "Debe seleccionar una categoría.");

            return "redirect:/producto/listado";
        }

        Optional<Categoria> categoriaOpt =
                categoriaService.getCategoria(
                        producto.getCategoria().getIdCategoria());

        if (categoriaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    "La categoría seleccionada no existe.");

            return "redirect:/producto/listado";
        }

        producto.setCategoria(categoriaOpt.get());

        productoService.save(producto);

        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage(
                        "mensaje.actualizado", null, Locale.getDefault()));

        return "redirect:/producto/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idProducto,
                           RedirectAttributes redirectAttributes) {

        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";

        try {
            productoService.delete(idProducto);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "categoria.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "categoria.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "categoria.error03";
        }

        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(
                        detalle, null, Locale.getDefault()));

        return "redirect:/producto/listado";
    }

    @GetMapping("/modificar/{idProducto}")
    public String modificar(@PathVariable("idProducto") Integer idProducto,
                            Model model,
                            RedirectAttributes redirectAttributes) {

        Optional<Producto> productoOpt =
                productoService.getProducto(idProducto);

        if (productoOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage(
                            "categoria.error01", null, Locale.getDefault()));

            return "redirect:/producto/listado";
        }

        model.addAttribute("producto", productoOpt.get());

        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);

        return "producto/modifica.producto";
    }
}
