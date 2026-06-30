import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../api/axios';
import { LayoutDashboard, Plus, LogOut, Clock, Users, Shield } from 'lucide-react';

export default function Dashboard() {
  const { user, logout } = useAuth();
  const [boards, setBoards] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [newBoardName, setNewBoardName] = useState('');
  const [newBoardDesc, setNewBoardDesc] = useState('');

  useEffect(() => {
    fetchBoards();
  }, []);

  const fetchBoards = async () => {
    try {
      const res = await api.get('/boards');
      if (res.data.success) setBoards(res.data.data);
    } catch (err) {
      console.error(err);
    }
  };

  const handleCreateBoard = async (e) => {
    e.preventDefault();
    try {
      await api.post('/boards', { name: newBoardName, description: newBoardDesc });
      setShowModal(false);
      setNewBoardName('');
      setNewBoardDesc('');
      fetchBoards();
    } catch (err) {
      console.error(err);
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh', width: '100%' }}>
      <header className="glass-panel" style={{ margin: '1rem', padding: '1rem 2rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderRadius: 'var(--radius-xl)' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <div style={{ background: 'linear-gradient(135deg, var(--accent-primary), var(--accent-secondary))', padding: '0.6rem', borderRadius: 'var(--radius-md)', boxShadow: 'var(--shadow-glow)' }}>
            <LayoutDashboard size={20} color="white" />
          </div>
          <h1 style={{ fontSize: '1.25rem', fontWeight: 'bold', background: 'linear-gradient(to right, #fff, #a5b4fc)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent' }}>TaskManager</h1>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem' }}>
          {user.role === 'ROLE_ADMIN' && (
            <Link to="/admin" className="btn-secondary" style={{ padding: '0.5rem 1rem' }}>
              <Shield size={16} style={{ marginRight: '0.5rem' }} /> Admin Panel
            </Link>
          )}
          <span style={{ color: 'var(--text-secondary)', fontSize: '0.875rem' }}>Welcome, <span style={{ color: 'var(--text-primary)', fontWeight: '600' }}>{user.username}</span></span>
          <button onClick={logout} className="btn-secondary" style={{ padding: '0.5rem 1rem' }}>
            <LogOut size={16} style={{ marginRight: '0.5rem' }} /> Logout
          </button>
        </div>
      </header>

      <main style={{ flex: 1, padding: '2rem', maxWidth: '1200px', margin: '0 auto', width: '100%' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2.5rem' }}>
          <div>
            <h2 style={{ fontSize: '1.75rem', fontWeight: 'bold', marginBottom: '0.25rem' }}>Your Workspaces</h2>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.875rem' }}>Manage and organize your projects.</p>
          </div>
          <button onClick={() => setShowModal(true)} className="btn-primary">
            <Plus size={18} style={{ marginRight: '0.5rem' }} /> Create Board
          </button>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '1.5rem' }}>
          {boards.map(board => (
            <Link key={board.id} to={`/b/${board.id}`} className="glass-panel animate-fade-in kanban-card" style={{ display: 'block', padding: '1.5rem' }}>
              <h3 style={{ fontSize: '1.25rem', fontWeight: '600', marginBottom: '0.75rem', color: 'var(--text-primary)' }}>{board.name}</h3>
              <p style={{ color: 'var(--text-secondary)', marginBottom: '1.5rem', fontSize: '0.875rem', minHeight: '40px', lineHeight: '1.6' }}>{board.description || 'No description provided.'}</p>
              
              <div style={{ display: 'flex', gap: '1.25rem', color: 'var(--text-muted)', fontSize: '0.75rem', borderTop: '1px solid var(--border-color)', paddingTop: '1rem' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.375rem' }}><Users size={14} /> {board.memberCount || 1} Members</div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.375rem' }}><Clock size={14} /> {new Date(board.createdAt).toLocaleDateString()}</div>
              </div>
            </Link>
          ))}
          {boards.length === 0 && (
            <div className="glass-panel" style={{ gridColumn: '1 / -1', textAlign: 'center', padding: '5rem 2rem', color: 'var(--text-secondary)' }}>
              <div style={{ display: 'inline-flex', background: 'rgba(99, 102, 241, 0.1)', padding: '1rem', borderRadius: '50%', marginBottom: '1rem' }}>
                <LayoutDashboard size={32} color="var(--accent-primary)" />
              </div>
              <h3 style={{ fontSize: '1.25rem', fontWeight: '600', color: 'var(--text-primary)', marginBottom: '0.5rem' }}>No boards found</h3>
              <p style={{ marginBottom: '1.5rem' }}>You don't have any workspaces yet. Create one to get started!</p>
              <button onClick={() => setShowModal(true)} className="btn-primary">
                <Plus size={18} style={{ marginRight: '0.5rem' }} /> Create Board
              </button>
            </div>
          )}
        </div>
      </main>

      {showModal && (
        <div className="animate-fade-in" style={{ position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.6)', backdropFilter: 'blur(4px)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 50 }}>
          <div className="glass-modal" style={{ padding: '2.5rem', borderRadius: 'var(--radius-xl)', width: '100%', maxWidth: '450px' }}>
            <h2 style={{ fontSize: '1.5rem', fontWeight: 'bold', marginBottom: '1.5rem' }}>Create New Board</h2>
            <form onSubmit={handleCreateBoard} style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
              <div>
                <label style={{ display: 'block', fontSize: '0.875rem', marginBottom: '0.5rem', color: 'var(--text-secondary)' }}>Board Name</label>
                <input type="text" value={newBoardName} onChange={(e) => setNewBoardName(e.target.value)} required autoFocus placeholder="e.g. Project Alpha" style={{ width: '100%' }} />
              </div>
              <div>
                <label style={{ display: 'block', fontSize: '0.875rem', marginBottom: '0.5rem', color: 'var(--text-secondary)' }}>Description</label>
                <textarea value={newBoardDesc} onChange={(e) => setNewBoardDesc(e.target.value)} rows="3" placeholder="What is this board for?" style={{ width: '100%' }}></textarea>
              </div>
              <div style={{ display: 'flex', gap: '1rem', marginTop: '1rem' }}>
                <button type="button" onClick={() => setShowModal(false)} className="btn-secondary" style={{ flex: 1 }}>Cancel</button>
                <button type="submit" className="btn-primary" style={{ flex: 1 }}>Create Board</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
