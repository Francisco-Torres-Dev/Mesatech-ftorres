import { useEffect, useState } from 'react';
import api from '../services/api';

export default function CatalogoPage() {
  const [catalogo, setCatalogo] = useState({ categorias: [], prioridades: [] });
  const [auditorias, setAuditorias] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');

  // Estado para creación de categoría (RabbitMQ)
  const [nombre, setNombre] = useState('');
  const [descripcion, setDescripcion] = useState('');
  const [creando, setCreando] = useState(false);
  const [mensajeExito, setMensajeExito] = useState('');

  // Estado para edición de prioridad (Kafka: mesatech.catalogo.prioridades)
  const [editPrioridadId, setEditPrioridadId] = useState('');
  const [editPrioridadNombre, setEditPrioridadNombre] = useState('');

  const cargar = () => {
    setCargando(true);
    setError('');
    Promise.all([
      api.get('/v1/catalogo'),
      api.get('/v1/catalogo/auditoria-prioridades').catch(() => ({ data: [] }))
    ])
      .then(([resCat, resAud]) => {
        const priorities = resCat.data.filter((item) => item.nivel !== undefined);
        setCatalogo({
          categorias: resCat.data.filter((item) => item.descripcion !== undefined && item.nivel === undefined),
          prioridades: priorities,
        });
        setAuditorias(resAud.data || []);
        if (priorities.length > 0 && !editPrioridadId) {
          setEditPrioridadId(String(priorities[0].id));
          setEditPrioridadNombre(priorities[0].nombre);
        }
      })
      .catch((requestError) => {
        setError(requestError.message || 'No se pudo cargar el catálogo');
      })
      .finally(() => setCargando(false));
  };

  useEffect(() => { cargar(); }, []);

  const handleCrearCategoria = async (e) => {
    e.preventDefault();
    if (!nombre.trim()) return;
    setCreando(true);
    setError('');
    setMensajeExito('');

    try {
      await api.post('/v1/catalogo/categorias', {
        nombre: nombre.trim(),
        descripcion: descripcion.trim() || 'Categoría de soporte técnico',
      });
      setMensajeExito(`¡Categoría "${nombre}" creada en RDS Catálogo y evento "categoria.creada" emitido a RabbitMQ!`);
      setNombre('');
      setDescripcion('');
      cargar();
    } catch (err) {
      setError(err.message || 'Error al crear la categoría');
    } finally {
      setCreando(false);
    }
  };

  const handleActualizarPrioridad = async (e) => {
    e.preventDefault();
    if (!editPrioridadId || !editPrioridadNombre.trim()) return;
    const pri = catalogo.prioridades.find((p) => String(p.id) === String(editPrioridadId));
    if (!pri) return;

    setError('');
    setMensajeExito('');
    try {
      await api.put(`/v1/catalogo/prioridades/${pri.id}`, {
        nombre: editPrioridadNombre,
        nivel: pri.nivel,
        activo: true,
      });
      setMensajeExito(`Prioridad ID ${pri.id} actualizada y evento publicado en Kafka (mesatech.catalogo.prioridades)!`);
      setTimeout(cargar, 600);
    } catch (err) {
      setError(err.message || 'Error al actualizar prioridad');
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
        <h2>Catálogo de Soporte (RabbitMQ + Kafka)</h2>
        {cargando && <p className="muted">Cargando catálogo...</p>}
        {error && <p className="error" style={{ color: '#fc8181', padding: '10px', background: 'rgba(254, 178, 178, 0.1)', borderRadius: '8px' }}>{error}</p>}
        {mensajeExito && <p style={{ color: '#68d391', padding: '10px', background: 'rgba(104, 211, 145, 0.1)', borderRadius: '8px' }}>{mensajeExito}</p>}

        <div className="grid" style={{ marginBottom: '24px' }}>
          <div className="card">
            <h3>➕ Nueva Categoría (RabbitMQ)</h3>
            <p className="muted" style={{ fontSize: '13px', marginBottom: '12px' }}>
              Guarda en <strong>RDS Catálogo</strong> y emite <code>categoria.creada</code> a RabbitMQ.
            </p>
            <form className="form" onSubmit={handleCrearCategoria}>
              <label>
                Nombre de la Categoría
                <input type="text" placeholder="Ej: Cloud AWS" value={nombre} onChange={(e) => setNombre(e.target.value)} required />
              </label>
              <label>
                Descripción
                <input type="text" placeholder="Ej: Infraestructura en AWS" value={descripcion} onChange={(e) => setDescripcion(e.target.value)} />
              </label>
              <button type="submit" disabled={creando}>
                {creando ? 'Creando...' : 'Crear Categoría (RabbitMQ)'}
              </button>
            </form>
          </div>

          <div className="card">
            <h3>✏️ Cambiar Nombre de Prioridad (Kafka)</h3>
            <p className="muted" style={{ fontSize: '13px', marginBottom: '12px' }}>
              Emite evento a <code>mesatech.catalogo.prioridades</code> (3 particiones) para clasificar entre <strong>CORRECCION_FORMATO</strong> y <strong>REQUIERE_REVISION</strong>.
            </p>
            <form className="form" onSubmit={handleActualizarPrioridad}>
              <label>
                Prioridad
                <select
                  value={editPrioridadId}
                  onChange={(e) => {
                    setEditPrioridadId(e.target.value);
                    const found = catalogo.prioridades.find((p) => String(p.id) === e.target.value);
                    if (found) setEditPrioridadNombre(found.nombre);
                  }}
                >
                  {catalogo.prioridades.map((p) => (
                    <option key={p.id} value={p.id}>{p.nombre} (ID: {p.id}, Nivel {p.nivel})</option>
                  ))}
                </select>
              </label>
              <label>
                Nuevo Nombre
                <input type="text" value={editPrioridadNombre} onChange={(e) => setEditPrioridadNombre(e.target.value)} required />
              </label>
              <button type="submit">Actualizar Prioridad (Kafka)</button>
            </form>
          </div>
        </div>

        <div className="grid" style={{ marginBottom: '24px' }}>
          <div className="card">
            <h3>Categorías Maestras ({catalogo.categorias.length})</h3>
            <ul>
              {catalogo.categorias.map((c) => (
                <li key={c.id} style={{ marginBottom: '8px' }}>
                  <strong>{c.nombre}</strong> (ID: {c.id})
                  {c.descripcion && <span className="muted" style={{ display: 'block', fontSize: '13px' }}>{c.descripcion}</span>}
                </li>
              ))}
            </ul>
          </div>
          <div className="card">
            <h3>Prioridades ({catalogo.prioridades.length})</h3>
            <ul>
              {catalogo.prioridades.map((p) => (
                <li key={p.id} style={{ marginBottom: '8px' }}>
                  <strong>{p.nombre}</strong> (ID: {p.id}) — Nivel {p.nivel}
                </li>
              ))}
            </ul>
          </div>
        </div>

        <div className="card">
          <h3>Auditoría Kafka de Prioridades (RDS Catálogo)</h3>
          <table className="table">
            <thead>
              <tr>
                <th>Event ID</th>
                <th>Prioridad ID</th>
                <th>Anterior</th>
                <th>Nuevo</th>
                <th>Clasificación</th>
                <th>Partición / Offset</th>
              </tr>
            </thead>
            <tbody>
              {auditorias.map((a) => (
                <tr key={a.id}>
                  <td><code>{a.eventId}</code></td>
                  <td>{a.prioridadId}</td>
                  <td>{a.nombreAnterior}</td>
                  <td>{a.nombreNuevo}</td>
                  <td><span className="status-pill">{a.clasificacion}</span></td>
                  <td>P{a.particion} / {a.offsetMsg}</td>
                </tr>
              ))}
              {auditorias.length === 0 && (
                <tr><td colSpan="6" className="muted">Aún no hay cambios de prioridad auditados.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </main>
    </div>
  );
}
