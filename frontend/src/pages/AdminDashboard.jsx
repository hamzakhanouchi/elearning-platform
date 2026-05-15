import React, { useState, useEffect } from 'react';
import api from '../services/api';

function AdminDashboard() {
    const [trainers, setTrainers] = useState([]);
    const [students, setStudents] = useState([]);
    const [allCourses, setAllCourses] = useState([]);
    const [newTrainer, setNewTrainer] = useState({ username: '', email: '', password: '' });
    const [message, setMessage] = useState('');
    const [editingUser, setEditingUser] = useState(null);

    useEffect(() => { fetchData(); }, []);
    const fetchData = async () => {
        try {
            const [t, s, c] = await Promise.all([ api.get('/admin/trainers'), api.get('/admin/students'), api.get('/admin/courses') ]);
            setTrainers(t.data); setStudents(s.data); setAllCourses(c.data);
        } catch(e) { console.error(e); }
    };
    const addTrainer = async (e) => {
        e.preventDefault();
        try {
            await api.post('/admin/trainers', newTrainer);
            setMessage(`Formateur ${newTrainer.username} ajouté`);
            setNewTrainer({ username: '', email: '', password: '' });
            fetchData();
        } catch(err) { setMessage('Erreur'); }
        setTimeout(()=>setMessage(''),3000);
    };
    const deleteUser = async (id, type) => {
        if(window.confirm(`Supprimer ce ${type} ?`)){
            await api.delete(`/admin/users/${id}`);
            fetchData();
        }
    };
    const updateUser = async (e) => {
        e.preventDefault();
        await api.put(`/admin/users/${editingUser.id}`, { username: editingUser.username, email: editingUser.email, role: editingUser.role });
        setEditingUser(null);
        fetchData();
    };
    const renderList = (users, type) => (
        <div className="list-group">{users.map(u=>(
            <div key={u.id} className="list-group-item d-flex justify-content-between align-items-center">
                <div><strong>{u.username}</strong><br/><small>{u.email}</small></div>
                <div><button className="btn btn-sm btn-warning me-2" onClick={()=>setEditingUser({id:u.id,type,username:u.username,email:u.email,role:u.role})}>✏️</button><button className="btn btn-sm btn-danger" onClick={()=>deleteUser(u.id,type)}>🗑️</button></div>
            </div>
        ))}</div>
    );

    return (
        <div><div className="dashboard-header"><div className="container"><h1 className="greeting-text">Administration 🔐</h1><p>Gestion des utilisateurs et cours</p></div></div>
            <div className="container">
                {message && <div className="alert alert-info">{message}</div>}
                {editingUser && <div className="modal show d-block" style={{backgroundColor:'rgba(0,0,0,0.5)'}}><div className="modal-dialog"><div className="modal-content"><div className="modal-header"><h5>Modifier {editingUser.type}</h5><button className="btn-close" onClick={()=>setEditingUser(null)}></button></div><form onSubmit={updateUser}><div className="modal-body"><input className="form-control mb-2" value={editingUser.username} onChange={e=>setEditingUser({...editingUser,username:e.target.value})} required /><input className="form-control mb-2" type="email" value={editingUser.email} onChange={e=>setEditingUser({...editingUser,email:e.target.value})} required /><select className="form-select" value={editingUser.role} onChange={e=>setEditingUser({...editingUser,role:e.target.value})}><option value="STUDENT">Étudiant</option><option value="TRAINER">Formateur</option><option value="ADMIN">Admin</option></select></div><div className="modal-footer"><button type="button" className="btn btn-secondary" onClick={()=>setEditingUser(null)}>Annuler</button><button type="submit" className="btn btn-primary">Enregistrer</button></div></form></div></div></div>}
                <div className="row">
                    <div className="col-md-4"><div className="dashboard-card"><h5>Créer formateur</h5><form onSubmit={addTrainer}><input className="form-control mb-2" placeholder="username" value={newTrainer.username} onChange={e=>setNewTrainer({...newTrainer,username:e.target.value})} required /><input className="form-control mb-2" placeholder="email" type="email" value={newTrainer.email} onChange={e=>setNewTrainer({...newTrainer,email:e.target.value})} required /><input className="form-control mb-2" placeholder="password" type="password" value={newTrainer.password} onChange={e=>setNewTrainer({...newTrainer,password:e.target.value})} required /><button type="submit" className="btn btn-success w-100">Ajouter</button></form></div></div>
                    <div className="col-md-4"><div className="dashboard-card"><h5>Formateurs ({trainers.length})</h5>{renderList(trainers,'formateur')}</div></div>
                    <div className="col-md-4"><div className="dashboard-card"><h5>Étudiants ({students.length})</h5>{renderList(students,'étudiant')}</div></div>
                </div>
                <div className="dashboard-card mt-3"><h5>Tous les cours</h5><div className="list-group">{allCourses.map(c=><div key={c.id} className="list-group-item"><strong>{c.title}</strong> - {c.trainer?.username} - {c.duration}h</div>)}</div></div>
            </div>
        </div>
    );
}
export default AdminDashboard;