package com.example.accessingdatarest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/people")
@CrossOrigin(origins = "*") /* Pusimos * para que pueda permitir peticiones de cualquier origen
sin embargo sabemos que no es una buena practica y deberia estar unicamente el enlace de deploy de la web
y podria funcionar con live server para unicamente http://localhost:5500 que de aqui funcione pero para metodos
practicos le pusimos que acepte cualquier origen */

public class PersonController {

    @Autowired
    private PersonRepository personRepository;

    // GET - Listar todos
    @GetMapping
    public Iterable<Person> getAll() {
        String cached = Cache.getCacheValue("all");
        if (cached != null) {
            System.out.println("Retornando desde caché");
        }
        return personRepository.findAll();
    }

    // POST - Crear nuevo
    @PostMapping
    public Person create(@RequestBody Person person) {
        Person saved = personRepository.save(person);
        Cache.setCache(String.valueOf(saved.getId()), saved.getFirstName());
        return saved;
    }

    // PUT - Actualizar
    @PutMapping("/{id}")
    public ResponseEntity<Person> update(@PathVariable Long id, @RequestBody Person data) {
        return personRepository.findById(id).map(p -> {
            p.setFirstName(data.getFirstName());
            p.setLastName(data.getLastName());
            Person updated = personRepository.save(p);
            Cache.setCache(String.valueOf(id), updated.getFirstName());
            return ResponseEntity.ok(updated);
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE - Eliminar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!personRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        personRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}