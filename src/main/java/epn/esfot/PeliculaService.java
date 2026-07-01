package epn.esfot;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    @Autowired
    private PeliculaRepository repository;

    public List<Pelicula> listar() {
        return repository.findAll();
    }

}