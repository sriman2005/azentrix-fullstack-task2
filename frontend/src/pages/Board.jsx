import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../api/axios';
import { DragDropContext, Droppable, Draggable } from '@hello-pangea/dnd';
import { ArrowLeft, Plus, MoreHorizontal, Calendar, Flag } from 'lucide-react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

export default function Board() {
  const { boardId } = useParams();
  const { user } = useAuth();
  const [board, setBoard] = useState(null);
  const [columns, setColumns] = useState([]);
  const [loading, setLoading] = useState(true);
  const [stompClient, setStompClient] = useState(null);

  const [showCardModal, setShowCardModal] = useState(false);
  const [activeColumnId, setActiveColumnId] = useState(null);
  const [editingCardId, setEditingCardId] = useState(null);
  
  const [cardTitle, setCardTitle] = useState('');
  const [cardDesc, setCardDesc] = useState('');
  const [cardPriority, setCardPriority] = useState('MEDIUM');
  const [cardDueDate, setCardDueDate] = useState('');
  const [cardAssigneeId, setCardAssigneeId] = useState('');
  const [boardMembers, setBoardMembers] = useState([]);

  const [showColModal, setShowColModal] = useState(false);
  const [editingColumnId, setEditingColumnId] = useState(null);
  const [colName, setColName] = useState('');

  useEffect(() => {
    fetchBoardData();
    setupWebSocket();
    return () => {
      if (stompClient) stompClient.deactivate();
    };
  }, [boardId]);

  const setupWebSocket = () => {
    const socket = new SockJS('http://localhost:8080/ws');
    const client = new Client({
      webSocketFactory: () => socket,
      onConnect: () => {
        client.subscribe(`/topic/board/${boardId}`, (message) => {
          const event = JSON.parse(message.body);
          if (event.type === 'CARD_MOVED' || event.type === 'CARD_CREATED' || event.type === 'CARD_UPDATED' || event.type === 'CARD_DELETED' || event.type === 'COLUMN_CREATED' || event.type === 'COLUMN_UPDATED' || event.type === 'COLUMN_DELETED') {
            fetchBoardData(); // Simple sync for now: refetch
          }
        });
      }
    });
    client.activate();
    setStompClient(client);
  };

  const fetchBoardData = async () => {
    try {
      const boardRes = await api.get(`/boards/${boardId}`);
      if (boardRes.data.success) {
        setBoard(boardRes.data.data);
      }
      const colRes = await api.get(`/boards/${boardId}/columns`);
      if (colRes.data.success) {
        setColumns(colRes.data.data);
      }
      const memberRes = await api.get(`/boards/${boardId}/members`);
      if (memberRes.data.success) {
        setBoardMembers(memberRes.data.data);
      }
      setLoading(false);
    } catch (err) {
      console.error(err);
      setLoading(false);
    }
  };

  const onDragEnd = async (result) => {
    const { source, destination, draggableId } = result;
    if (!destination) return;
    if (source.droppableId === destination.droppableId && source.index === destination.index) return;

    // Optimistic UI update
    const sourceColIndex = columns.findIndex(c => c.id.toString() === source.droppableId);
    const destColIndex = columns.findIndex(c => c.id.toString() === destination.droppableId);
    
    const newColumns = [...columns];
    const sourceCol = newColumns[sourceColIndex];
    const destCol = newColumns[destColIndex];
    
    const sourceCards = [...(sourceCol.cards || [])];
    const destCards = source.droppableId === destination.droppableId ? sourceCards : [...(destCol.cards || [])];
    
    const [movedCard] = sourceCards.splice(source.index, 1);
    destCards.splice(destination.index, 0, movedCard);
    
    newColumns[sourceColIndex] = { ...sourceCol, cards: sourceCards };
    if (source.droppableId !== destination.droppableId) {
      newColumns[destColIndex] = { ...destCol, cards: destCards };
    }
    
    setColumns(newColumns);

    try {
      await api.put(`/cards/${draggableId}/move`, {
        targetColumnId: parseInt(destination.droppableId),
        newPosition: destination.index
      });
    } catch (err) {
      console.error(err);
      fetchBoardData(); // Revert on failure
    }
  };

  const handleAddColumn = async (e) => {
    e.preventDefault();
    try {
      if (editingColumnId) {
        await api.put(`/columns/${editingColumnId}`, { name: colName });
      } else {
        await api.post(`/boards/${boardId}/columns`, { name: colName, position: columns.length });
      }
      setShowColModal(false);
      setColName('');
      setEditingColumnId(null);
      fetchBoardData();
    } catch (err) {
      console.error(err);
    }
  };

  const handleDeleteColumn = async (columnId) => {
    if (!window.confirm('Are you sure you want to delete this column and all its cards?')) return;
    try {
      await api.delete(`/columns/${columnId}`);
      setShowColModal(false);
      fetchBoardData();
    } catch (err) {
      alert('Failed to delete column. Ensure you have permissions.');
    }
  };

  const handleAddCard = async (e) => {
    e.preventDefault();
    const payload = {
      title: cardTitle,
      description: cardDesc,
      priority: cardPriority,
      dueDate: cardDueDate || null,
      assigneeId: cardAssigneeId ? parseInt(cardAssigneeId) : null
    };

    try {
      if (editingCardId) {
        await api.put(`/cards/${editingCardId}`, payload);
      } else {
        await api.post(`/columns/${activeColumnId}/cards`, payload);
      }
      closeCardModal();
      fetchBoardData();
    } catch (err) {
      console.error(err);
      alert(err.response?.data?.message || 'Failed to save card. Members can only manage their own cards.');
    }
  };

  const handleDeleteCard = async (cardId) => {
    if (!window.confirm('Are you sure you want to delete this card?')) return;
    try {
      await api.delete(`/cards/${cardId}`);
      closeCardModal();
      fetchBoardData();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to delete card. Members can only manage their own cards.');
    }
  };

  const openEditCard = (card, colId) => {
    setEditingCardId(card.id);
    setActiveColumnId(colId);
    setCardTitle(card.title);
    setCardDesc(card.description || '');
    setCardPriority(card.priority || 'MEDIUM');
    setCardDueDate(card.dueDate ? card.dueDate.split('T')[0] : '');
    setCardAssigneeId(card.assignee ? card.assignee.id : '');
    setShowCardModal(true);
  };

  const openEditColumn = (column) => {
    setEditingColumnId(column.id);
    setColName(column.name);
    setShowColModal(true);
  };

  const closeCardModal = () => {
    setShowCardModal(false);
    setEditingCardId(null);
    setCardTitle('');
    setCardDesc('');
    setCardPriority('MEDIUM');
    setCardDueDate('');
    setCardAssigneeId('');
  };

  const closeColModal = () => {
    setShowColModal(false);
    setEditingColumnId(null);
    setColName('');
  };

  if (loading) return <div style={{ padding: '2rem', color: 'var(--text-secondary)' }}>Loading board...</div>;
  if (!board) return <div style={{ padding: '2rem', color: 'var(--danger)' }}>Board not found</div>;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', height: '100vh', width: '100%', overflow: 'hidden' }}>
      <header className="glass-panel" style={{ margin: '1rem', padding: '1rem 2rem', display: 'flex', alignItems: 'center', gap: '1rem', borderRadius: 'var(--radius-xl)' }}>
        <Link to="/" style={{ color: 'var(--text-secondary)', display: 'flex', alignItems: 'center', padding: '0.5rem', borderRadius: '50%', background: 'rgba(255,255,255,0.05)', transition: 'background 0.2s' }} onMouseOver={e => e.currentTarget.style.background = 'rgba(255,255,255,0.1)'} onMouseOut={e => e.currentTarget.style.background = 'rgba(255,255,255,0.05)'}>
          <ArrowLeft size={20} />
        </Link>
        <div style={{ width: '1px', height: '24px', background: 'var(--border-color)', margin: '0 0.5rem' }}></div>
        <h1 style={{ fontSize: '1.25rem', fontWeight: 'bold', background: 'linear-gradient(to right, #fff, #a5b4fc)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent' }}>{board.name}</h1>
      </header>

      <div style={{ flex: 1, padding: '1.5rem', overflowX: 'auto', overflowY: 'hidden', display: 'flex', alignItems: 'flex-start' }}>
        <DragDropContext onDragEnd={onDragEnd}>
          <div style={{ display: 'flex', gap: '1.5rem', height: '100%' }}>
            {columns.map((column) => (
              <div key={column.id} className="kanban-column" style={{ borderRadius: 'var(--radius-lg)', width: '320px', flexShrink: 0, display: 'flex', flexDirection: 'column', maxHeight: '100%', boxShadow: 'var(--shadow-md)' }}>
                <div style={{ padding: '1.25rem', borderBottom: '1px solid var(--border-color)', display: 'flex', justifyContent: 'space-between', alignItems: 'center', background: 'rgba(255,255,255,0.02)' }}>
                  <h3 style={{ fontWeight: '600', fontSize: '1rem', color: 'var(--text-primary)' }}>{column.name}</h3>
                  <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'center', color: 'var(--text-secondary)' }}>
                    <span style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: 'var(--accent-primary)', padding: '0.25rem 0.6rem', borderRadius: '1rem', fontSize: '0.75rem', fontWeight: '600' }}>{(column.cards || []).length}</span>
                    <MoreHorizontal onClick={() => openEditColumn(column)} size={18} style={{ cursor: 'pointer', transition: 'color 0.2s' }} onMouseOver={e => e.currentTarget.style.color = 'var(--text-primary)'} onMouseOut={e => e.currentTarget.style.color = 'var(--text-secondary)'} title="Edit Column" />
                  </div>
                </div>

                <Droppable droppableId={column.id.toString()}>
                  {(provided, snapshot) => (
                    <div 
                      ref={provided.innerRef} 
                      {...provided.droppableProps}
                      style={{ 
                        padding: '1rem', 
                        flex: 1, 
                        overflowY: 'auto',
                        backgroundColor: snapshot.isDraggingOver ? 'rgba(99, 102, 241, 0.05)' : 'transparent',
                        transition: 'background-color 0.2s ease'
                      }}
                    >
                      {(column.cards || []).map((card, index) => (
                        <Draggable key={card.id.toString()} draggableId={card.id.toString()} index={index}>
                          {(provided, snapshot) => (
                              <div
                              ref={provided.innerRef}
                              {...provided.draggableProps}
                              {...provided.dragHandleProps}
                              className="kanban-card"
                              onClick={(e) => {
                                // Prevent drag click from firing if needed, though simple click works
                                if (!snapshot.isDragging) {
                                  openEditCard(card, column.id);
                                }
                              }}
                              style={{
                                backgroundColor: 'var(--bg-secondary)',
                                padding: '1.25rem',
                                borderRadius: 'var(--radius-md)',
                                marginBottom: '0.75rem',
                                boxShadow: snapshot.isDragging ? 'var(--shadow-glow)' : 'var(--shadow-sm)',
                                border: '1px solid',
                                borderColor: snapshot.isDragging ? 'var(--accent-primary)' : 'var(--border-color)',
                                cursor: 'grab',
                                ...provided.draggableProps.style
                              }}
                            >
                              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.25rem', marginBottom: '0.5rem' }}>
                                {(card.labels || []).map((label, i) => (
                                  <span key={i} style={{ backgroundColor: 'var(--accent-primary)', color: 'white', padding: '0.125rem 0.5rem', borderRadius: '1rem', fontSize: '0.625rem', fontWeight: 'bold' }}>{label}</span>
                                ))}
                              </div>
                              <h4 style={{ fontSize: '0.875rem', fontWeight: '600', marginBottom: '0.5rem' }}>{card.title}</h4>
                              {card.description && <p style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', marginBottom: '1rem', display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>{card.description}</p>}
                              
                              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', color: 'var(--text-secondary)', fontSize: '0.75rem' }}>
                                {card.dueDate && (
                                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.25rem', color: new Date(card.dueDate) < new Date() ? 'var(--danger)' : 'inherit' }}>
                                    <Calendar size={14} /> {new Date(card.dueDate).toLocaleDateString()}
                                  </div>
                                )}
                                {card.priority && (
                                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.25rem', color: card.priority === 'HIGH' || card.priority === 'URGENT' ? 'var(--danger)' : card.priority === 'MEDIUM' ? '#eab308' : '#3b82f6' }}>
                                    <Flag size={14} />
                                  </div>
                                )}
                                {card.assignee && (
                                  <div style={{ width: '20px', height: '20px', borderRadius: '50%', backgroundColor: 'var(--accent-primary)', color: 'white', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '0.625rem', fontWeight: 'bold' }} title={card.assignee.username}>
                                    {card.assignee.username.charAt(0).toUpperCase()}
                                  </div>
                                )}
                              </div>
                            </div>
                          )}
                        </Draggable>
                      ))}
                      {provided.placeholder}
                    </div>
                  )}
                </Droppable>

                <div style={{ padding: '1rem', borderTop: '1px solid var(--border-color)', background: 'rgba(255,255,255,0.01)' }}>
                  <button onClick={() => { setActiveColumnId(column.id); setShowCardModal(true); }} style={{ width: '100%', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem', color: 'var(--text-secondary)', background: 'rgba(255,255,255,0.03)', border: '1px dashed var(--border-color)', padding: '0.75rem', cursor: 'pointer', borderRadius: 'var(--radius-md)', transition: 'all 0.2s' }} onMouseOver={e => { e.currentTarget.style.backgroundColor = 'rgba(255,255,255,0.08)'; e.currentTarget.style.color = 'var(--text-primary)' }} onMouseOut={e => { e.currentTarget.style.backgroundColor = 'rgba(255,255,255,0.03)'; e.currentTarget.style.color = 'var(--text-secondary)' }}>
                    <Plus size={16} /> Add a card
                  </button>
                </div>
              </div>
            ))}
            
            <div style={{ width: '300px', flexShrink: 0 }}>
              <button onClick={() => setShowColModal(true)} style={{ width: '100%', display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--text-primary)', backgroundColor: 'rgba(255,255,255,0.05)', border: '1px dashed var(--border-color)', padding: '1rem', cursor: 'pointer', borderRadius: 'var(--radius-lg)', transition: 'background-color 0.2s', fontWeight: '600' }} onMouseOver={e => e.currentTarget.style.backgroundColor = 'rgba(255,255,255,0.1)'} onMouseOut={e => e.currentTarget.style.backgroundColor = 'rgba(255,255,255,0.05)'}>
                <Plus size={18} /> Add another column
              </button>
            </div>
          </div>
        </DragDropContext>
      </div>

      {showCardModal && (
        <div className="animate-fade-in" style={{ position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.6)', backdropFilter: 'blur(4px)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 50 }}>
          <div className="glass-modal" style={{ padding: '2.5rem', borderRadius: 'var(--radius-xl)', width: '100%', maxWidth: '450px' }}>
            <h2 style={{ fontSize: '1.5rem', fontWeight: 'bold', marginBottom: '1.5rem' }}>{editingCardId ? 'Edit Card' : 'Create New Card'}</h2>
            <form onSubmit={handleAddCard} style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
              <div>
                <label style={{ display: 'block', fontSize: '0.875rem', marginBottom: '0.5rem', color: 'var(--text-secondary)' }}>Card Title</label>
                <input type="text" value={cardTitle} onChange={(e) => setCardTitle(e.target.value)} required autoFocus placeholder="e.g. Update user settings" style={{ width: '100%' }} />
              </div>
              <div>
                <label style={{ display: 'block', fontSize: '0.875rem', marginBottom: '0.5rem', color: 'var(--text-secondary)' }}>Description</label>
                <textarea value={cardDesc} onChange={(e) => setCardDesc(e.target.value)} rows="3" placeholder="Additional details" style={{ width: '100%' }}></textarea>
              </div>
              <div>
                <label style={{ display: 'block', fontSize: '0.875rem', marginBottom: '0.5rem', color: 'var(--text-secondary)' }}>Priority</label>
                <select value={cardPriority} onChange={(e) => setCardPriority(e.target.value)} style={{ width: '100%' }}>
                  <option value="LOW">Low</option>
                  <option value="MEDIUM">Medium</option>
                  <option value="HIGH">High</option>
                  <option value="URGENT">Urgent</option>
                </select>
              </div>
              <div style={{ display: 'flex', gap: '1rem' }}>
                <div style={{ flex: 1 }}>
                  <label style={{ display: 'block', fontSize: '0.875rem', marginBottom: '0.5rem', color: 'var(--text-secondary)' }}>Due Date</label>
                  <input type="date" value={cardDueDate} onChange={(e) => setCardDueDate(e.target.value)} style={{ width: '100%' }} />
                </div>
                <div style={{ flex: 1 }}>
                  <label style={{ display: 'block', fontSize: '0.875rem', marginBottom: '0.5rem', color: 'var(--text-secondary)' }}>Assignee</label>
                  <select value={cardAssigneeId} onChange={(e) => setCardAssigneeId(e.target.value)} style={{ width: '100%' }}>
                    <option value="">Unassigned</option>
                    {boardMembers.map(member => (
                      <option key={member.id} value={member.user.id}>{member.user.username}</option>
                    ))}
                  </select>
                </div>
              </div>
              <div style={{ display: 'flex', gap: '1rem', marginTop: '1rem' }}>
                {editingCardId && (
                  <button type="button" onClick={() => handleDeleteCard(editingCardId)} className="btn-secondary" style={{ flex: 1, borderColor: 'var(--danger)', color: 'var(--danger)' }}>Delete</button>
                )}
                <button type="button" onClick={closeCardModal} className="btn-secondary" style={{ flex: 1 }}>Cancel</button>
                <button type="submit" className="btn-primary" style={{ flex: 1 }}>{editingCardId ? 'Update' : 'Create'}</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {showColModal && (
        <div className="animate-fade-in" style={{ position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.6)', backdropFilter: 'blur(4px)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 50 }}>
          <div className="glass-modal" style={{ padding: '2.5rem', borderRadius: 'var(--radius-xl)', width: '100%', maxWidth: '400px' }}>
            <h2 style={{ fontSize: '1.5rem', fontWeight: 'bold', marginBottom: '1.5rem' }}>{editingColumnId ? 'Edit Column' : 'Create New Column'}</h2>
            <form onSubmit={handleAddColumn} style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
              <div>
                <label style={{ display: 'block', fontSize: '0.875rem', marginBottom: '0.5rem', color: 'var(--text-secondary)' }}>Column Name</label>
                <input type="text" value={colName} onChange={(e) => setColName(e.target.value)} required autoFocus placeholder="e.g. Backlog" style={{ width: '100%' }} />
              </div>
              <div style={{ display: 'flex', gap: '1rem', marginTop: '1rem' }}>
                {editingColumnId && (
                  <button type="button" onClick={() => handleDeleteColumn(editingColumnId)} className="btn-secondary" style={{ flex: 1, borderColor: 'var(--danger)', color: 'var(--danger)' }}>Delete</button>
                )}
                <button type="button" onClick={closeColModal} className="btn-secondary" style={{ flex: 1 }}>Cancel</button>
                <button type="submit" className="btn-primary" style={{ flex: 1 }}>{editingColumnId ? 'Update' : 'Create'}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
