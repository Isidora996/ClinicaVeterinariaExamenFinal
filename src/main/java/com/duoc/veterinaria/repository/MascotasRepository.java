package com.duoc.veterinaria.repository;

import com.duoc.veterinaria.dao.MascotasDaoException;
import com.duoc.veterinaria.model.Mascota;

import java.util.List;

public interface MascotasRepository {
    List<Mascota> obtenerMascotas() throws MascotasDaoException;
    Mascota obtenerMascotaPorId(Long id) throws MascotasDaoException;
    void crearMascota(Mascota mascota) throws MascotasDaoException;
    void actualizarMascota(Long id, Mascota mascota) throws MascotasDaoException;
    void eliminarMascotaPorId(Long id) throws MascotasDaoException;
}
