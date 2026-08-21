package com.tecsup.catalogo.pedidos.repository;

import com.tecsup.catalogo.pedidos.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}