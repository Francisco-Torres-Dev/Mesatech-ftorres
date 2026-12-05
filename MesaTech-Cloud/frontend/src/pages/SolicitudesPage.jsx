import { useEffect, useState } from 'react';
import { useAuth } from '../auth/AuthProvider';
import api from '../services/api';

export default function SolicitudesPage() {
  const { user } = useAuth();
  const [solicitudes, setSolicitudes] = useState([]);
  const [seguimientos, setSeguimientos] = useState([]);
  const [historial, setHistorial] = useState([]);

  const cargarTodo = () => {
    if (!user) return;
    const endpoint = user.rol === 'CLIENTE' ? `/v1/solicitudes/mias?email=${encodeURIComponent(user.email)}` : '/v1/solicitudes';
    api.get(endpoint).then((res) => setSolicitudes(res.data)).catch((err) => alert(err.message));
    api.get('/v1/solicitudes/seguimiento').then((res) => setSeguimientos(res.data || [])).catch(() => {});
    api.get('/v1/solicitudes/historial-kafka').then((res) => setHistorial(res.data || [])).catch(() => {});
  };

  useEffect(() => {
    cargarTodo();
  }, [user]);

  const updateEstado = async (id, estado) => {
    try {
      await api.put(`/v1/solicitudes/${id}/estado`, { estado, observacion: `Actualización a ${estado} desde frontend` });
      setTimeout(cargarTodo, 500);
    } catch (err) {
      alert(err.message);
    }
  };

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">MesaTech</div>
        <nav className="nav">
          <a href="/">Dashboard</a>
          <a href="/solicitudes">Solicitudes</a>
          <a href="/solicitudes/nueva">Crear solicitud</a>
          <a href="/catalogo">Catálogo</a>
          <a href="/perfil">Perfil</a>
        </nav>
      </aside>
      <main className="main">
        <h2>Solicitudes y Seguimiento Operativo (Kafka)</h2>
        <div className="card" style={{ marginBottom: '24px' }}>
          <table className="table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Título</th>
                <th>Estado</th>
                <th>Prioridad</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {solicitudes.map((s) => (
                <tr key={s.id}>
                  <td>{s.id}</td>
                  <td>{s.titulo}</td>
                  <td><span className="status-pill">{s.estado}</span></td>
                  <td>{s.prioridadNombre}</td>
                  <td style={{ display: 'flex', gap: '6px', flexWrap: 'wrap' }}>
                    {user?.rol !== 'CLIENTE' && (
                      <>
                        <button type="button" onClick={() => updateEstado(s.id, 'ASIGNADA')}>Asignar</button>
                        <button type="button" className="secondary" onClick={() => updateEstado(s.id, 'EN_PROCESO')}>En proceso</button>
                        <button type="button" onClick={() => updateEstado(s.id, 'RESUELTA')}>Resolver</button>
                        <button type="button" className="secondary" onClick={() => updateEstado(s.id, 'CERRADA')}>Cerrar</button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="grid">
          <div className="card">
            <h3>Seguimiento Atención (mesatech.solicitudes.creadas)</h3>
            <table className="table">
              <thead>
                <tr>
                  <th>Event ID</th>
                  <th>Sol. ID</th>
                  <th>Atención</th>
                  <th>Prioridad</th>
                  <th>Part / Offset</th>
                </tr>
              </thead>
              <tbody>
                {seguimientos.map((seg) => (
                  <tr key={seg.id}>
                    <td><code>{seg.eventId}</code></td>
                    <td>{seg.solicitudId}</td>
                    <td><span className="status-pill">{seg.tipoAtencion}</span></td>
                    <td>{seg.prioridadNombre}</td>
                    <td>P{seg.particion} / {seg.offsetMsg}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="card">
            <h3>Historial Estados (mesatech.solicitudes.estado)</h3>
            <table className="table">
              <thead>
                <tr>
                  <th>Event ID</th>
                  <th>Sol. ID</th>
                  <th>Transición</th>
                  <th>Seguimiento</th>
                  <th>Part / Offset</th>
                </tr>
              </thead>
              <tbody>
                {historial.map((h) => (
                  <tr key={h.id}>
                    <td><code>{h.eventId}</code></td>
                    <td>{h.solicitudId}</td>
                    <td>{h.estadoAnterior} → {h.estadoNuevo}</td>
                    <td><span className="status-pill">{h.estadoAtencion}</span></td>
                    <td>P{h.particion} / {h.offsetMsg}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </main>
    </div>
  );
}
