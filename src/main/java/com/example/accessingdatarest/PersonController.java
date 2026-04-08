package com.example.accessingdatarest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/people")
@CrossOrigin(origins = "*") // <-- Esto resuelve CORS en desarrollo
public class PersonController {

    @Autowired
    private PersonRepository personRepository;

    // GET - Listar todos
    @GetMapping
    public Iterable<Person> getAll() {
        String cached = Cache.getCacheValue("all");
        if (cached != null) {
            System.out.println("Retornando desde caché");
            // Aquí podrías deserializar; por ahora fuerza el repo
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