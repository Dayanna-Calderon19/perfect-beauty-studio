package com.perfectbeautystudio.repository;

import com.perfectbeautystudio.entity.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificacionRepositorio extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findTop30ByDestinatarioRolOrderByCreadoEnDesc(String destinatarioRol);

    List<Notificacion> findTop30ByDestinatarioRolAndPerfilIdOrderByCreadoEnDesc(String destinatarioRol, Long perfilId);

    long countByDestinatarioRolAndLeidaFalse(String destinatarioRol);

    long countByDestinatarioRolAndPerfilIdAndLeidaFalse(String destinatarioRol, Long perfilId);

    @Modifying
    @Query("UPDATE Notificacion n SET n.leida = true WHERE n.destinatarioRol = :rol AND n.leida = false")
    void marcarTodasLeidasAdmin(@Param("rol") String rol);

    @Modifying
    @Query("UPDATE Notificacion n SET n.leida = true WHERE n.destinatarioRol = :rol AND n.perfil.id = :perfilId AND n.leida = false")
    void marcarTodasLeidasCliente(@Param("rol") String rol, @Param("perfilId") Long perfilId);
}
