package com.duoc.veterinaria.repository;

import com.duoc.veterinaria.dao.MascotasDao;
import com.duoc.veterinaria.dao.MascotasDaoException;
import com.duoc.veterinaria.dao.MascotasDaoImpl;
import com.duoc.veterinaria.model.Mascota;

import java.util.List;

public class MascotasRepositoryImpl implements MascotasRepository {
    MascotasDao dao;

    public MascotasRepositoryImpl() {
        this.dao = new MascotasDaoImpl();
    }

    @Override
    public List<Mascota> obtenerMascotas() throws MascotasDaoException {
        return this.dao.obtenerMascotas();
    }

    @Override
    public Mascota obtenerMascotaPorId(Long id) throws MascotasDaoException {
        return this.dao.obtenerMascotaPorId(id);
    }

    @Override
    public void crearMascota(Mascota mascota) throws MascotasDaoException {
        this.dao.crearMascota(mascota);
    }

    @Override
    public void actualizarMascota(Long id, Mascota mascota) throws MascotasDaoException {
        this.dao.actualizarMascota(id, mascota);
    }

    @Override
    public void eliminarMascotaPorId(Long id) throws MascotasDaoException {
        this.dao.eliminarMascotaPorId(id);
    }
}
