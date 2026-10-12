package com.matias.taskly.repository;

import com.matias.taskly.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    /*
     * Busca las tareas de un usuario y las devuelve paginadas.
     *
     * Equivale conceptualmente a:
     * WHERE task.user.id = :userId
     */
    Page<Task> findByUser_Id(Long userId, Pageable pageable);

    /*
     * Busca una tarea solamente si pertenece al usuario indicado.
     *
     * Esto evita obtener una tarea de otro usuario usando únicamente su ID.
     */
    Optional<Task> findByIdAndUser_Id(Long taskId, Long userId);

    /*
     * Elimina una tarea solamente si pertenece al usuario indicado.
     *
     * La condición por userId evita que un usuario elimine tareas ajenas.
     */
    void deleteByIdAndUser_Id(Long taskId, Long userId);

    /*
     * Comprueba si existe una tarea con ese ID
     * y si además pertenece al usuario indicado.
     */
    boolean existsByIdAndUser_Id(Long taskId, Long userId);
}