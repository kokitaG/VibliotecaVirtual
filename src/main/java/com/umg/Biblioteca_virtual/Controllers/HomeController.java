package com.umg.Biblioteca_virtual.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/inicio")
    public String Inicio (){
        return "inicio";
    }

    @GetMapping("/libros")
    public String Libros (){
        return "libros";
    }

    @GetMapping("/login")
    public String Login (){
        return "login";
    }

    @GetMapping("/politicas")
    public String politicas (){
        return "politicas";
    }

    @GetMapping("/prestamos")
    public String prestamos () {
        return "prestamos";
    }

        @GetMapping("/reservas")
        public String reservas (){
            return "reservas";
    }

    @GetMapping("/usuario")
    public String usuario () {
        return "usuario";
    }

}
