import React, { useState, useEffect } from 'react';
import api from '../services/api';

function TrainerDashboard() {
    const [courses, setCourses] = useState([]);
    const [showCourseForm, setShowCourseForm] = useState(false);
    const [editingCourse, setEditingCourse] = useState(null);
    const [courseForm, setCourseForm] = useState({ title: '', description: '', duration: '' });
    const [lessonForm, setLessonForm] = useState({ title: '', content: '', orderIndex: 0, courseId: '', contentUrl: '', contentType: 'TEXT' });
    const [quizForm, setQuizForm] = useState({ courseId: '', title: 'Quiz Final', description: '', passingScore: 70 });
    const [activeTab, setActiveTab] = useState('courses');

    useEffect(() => { fetchCourses(); }, []);
    const fetchCourses = () => api.get('/courses/my').then(res => setCourses(res.data)).catch(console.error);

    const handleCourseSubmit = async (e) => {
        e.preventDefault();
        try {
            if (editingCourse) await api.put(`/courses/${editingCourse.id}`, courseForm);
            else await api.post('/courses', courseForm);
            setShowCourseForm(false); setEditingCourse(null); setCourseForm({ title: '', description: '', duration: '' });
            fetchCourses();
        } catch (err) { alert(err.response?.data?.error); }
    };
    const deleteCourse = async (id) => { if (window.confirm('Supprimer ?')) { await api.delete(`/courses/${id}`); fetchCourses(); } };
    const addLesson = async (e) => {
        e.preventDefault();
        if (!lessonForm.courseId) return alert('Choisissez un cours');
        try {
            await api.post(`/courses/${lessonForm.courseId}/lessons`, lessonForm);
            setLessonForm({ title: '', content: '', orderIndex: 0, courseId: '', contentUrl: '', contentType: 'TEXT' });
            alert('Leçon ajoutée');
            fetchCourses();
        } catch (err) { alert('Erreur'); }
    };
    const createQuiz = async (e) => {
        e.preventDefault();
        if (!quizForm.courseId) return alert('Choisissez un cours');
        try {
            await api.post(`/quizzes/courses/${quizForm.courseId}/quiz`, { title: quizForm.title, description: quizForm.description, passingScore: quizForm.passingScore });
            alert('Quiz créé');
            setQuizForm({ courseId: '', title: 'Quiz Final', description: '', passingScore: 70 });
        } catch (err) { alert(err.response?.data?.error); }
    };
    const totalLessons = courses.reduce((s,c) => s + (c.lessons?.length||0), 0);

    return (
        <div>
            <div className="dashboard-header">
                <div className="container">
                    <div className="row align-items-center">
                        <div className="col-md-8"><h1 className="greeting-text">Espace Formateur 🎓</h1><p className="subtitle-text">Gérez vos cours</p></div>
                        <div className="col-md-4"><div className="dashboard-stats-card"><div className="stat-number">{courses.length}</div><div className="stat-label">Cours créés</div><div className="stat-number mt-2">{totalLessons}</div><div className="stat-label">Leçons totales</div></div></div>
                    </div>
                </div>
            </div>
            <div className="container">
                <ul className="nav nav-tabs mb-4">
                    <li className="nav-item"><button className={`nav-link ${activeTab === 'courses' ? 'active' : ''}`} onClick={() => setActiveTab('courses')}>📚 Mes cours ({courses.length})</button></li>
                    <li className="nav-item"><button className={`nav-link ${activeTab === 'add-lesson' ? 'active' : ''}`} onClick={() => setActiveTab('add-lesson')}>➕ Ajouter leçon</button></li>
                    <li className="nav-item"><button className={`nav-link ${activeTab === 'quiz' ? 'active' : ''}`} onClick={() => setActiveTab('quiz')}>📝 Quiz</button></li>
                </ul>

                {activeTab === 'courses' && (
                    <>
                        <div className="d-flex justify-content-between mb-4"><h3>Mes formations</h3><button className="btn btn-primary" onClick={() => { setEditingCourse(null); setCourseForm({ title: '', description: '', duration: '' }); setShowCourseForm(!showCourseForm); }}>{showCourseForm ? 'Annuler' : '+ Nouveau cours'}</button></div>
                        {showCourseForm && <div className="dashboard-card mb-4"><form onSubmit={handleCourseSubmit}><input className="form-control mb-2" placeholder="Titre" value={courseForm.title} onChange={e=>setCourseForm({...courseForm,title:e.target.value})} required /><textarea className="form-control mb-2" placeholder="Description" rows="3" value={courseForm.description} onChange={e=>setCourseForm({...courseForm,description:e.target.value})} /><input type="number" className="form-control mb-2" placeholder="Durée (h)" value={courseForm.duration} onChange={e=>setCourseForm({...courseForm,duration:e.target.value})} required /><button type="submit" className="btn btn-success">{editingCourse ? 'Modifier' : 'Créer'}</button></form></div>}
                        <div className="row">{courses.map(c=>(
                            <div key={c.id} className="col-md-6 mb-3"><div className="dashboard-card"><div className="d-flex justify-content-between"><h5>{c.title}</h5><span className="badge bg-primary">{c.duration}h</span></div><p className="text-muted small">{c.description?.substring(0,100)}</p><div className="d-flex gap-2"><button className="btn btn-sm btn-warning" onClick={()=>{ setEditingCourse(c); setCourseForm(c); setShowCourseForm(true); }}>✏️ Modifier</button><button className="btn btn-sm btn-danger" onClick={()=>deleteCourse(c.id)}>🗑️ Supprimer</button></div><small className="text-muted">📖 {c.lessons?.length||0} leçons</small></div></div>
                        ))}</div>
                    </>
                )}

                {activeTab === 'add-lesson' && (
                    <div className="dashboard-card"><form onSubmit={addLesson}>
                        <select className="form-select mb-2" value={lessonForm.courseId} onChange={e=>setLessonForm({...lessonForm,courseId:e.target.value})} required><option value="">Sélectionner un cours</option>{courses.map(c=><option key={c.id} value={c.id}>{c.title}</option>)}</select>
                        <input className="form-control mb-2" placeholder="Titre" value={lessonForm.title} onChange={e=>setLessonForm({...lessonForm,title:e.target.value})} required />
                        <select className="form-select mb-2" value={lessonForm.contentType} onChange={e=>setLessonForm({...lessonForm,contentType:e.target.value})}><option value="TEXT">📝 Texte</option><option value="VIDEO">🎥 Vidéo</option><option value="PDF">📄 PDF</option></select>
                        {lessonForm.contentType !== 'TEXT' && <input className="form-control mb-2" placeholder="URL" value={lessonForm.contentUrl} onChange={e=>setLessonForm({...lessonForm,contentUrl:e.target.value})} />}
                        <textarea className="form-control mb-2" placeholder="Contenu" rows="3" value={lessonForm.content} onChange={e=>setLessonForm({...lessonForm,content:e.target.value})} />
                        <input type="number" className="form-control mb-2" placeholder="Ordre" value={lessonForm.orderIndex} onChange={e=>setLessonForm({...lessonForm,orderIndex:parseInt(e.target.value)})} required />
                        <button type="submit" className="btn btn-primary w-100">➕ Ajouter</button>
                    </form></div>
                )}

                {activeTab === 'quiz' && (
                    <div className="dashboard-card"><form onSubmit={createQuiz}>
                        <select className="form-select mb-2" value={quizForm.courseId} onChange={e=>setQuizForm({...quizForm,courseId:e.target.value})} required><option value="">Choisir un cours</option>{courses.map(c=><option key={c.id} value={c.id}>{c.title}</option>)}</select>
                        <input className="form-control mb-2" placeholder="Titre du quiz" value={quizForm.title} onChange={e=>setQuizForm({...quizForm,title:e.target.value})} />
                        <textarea className="form-control mb-2" placeholder="Description" rows="2" value={quizForm.description} onChange={e=>setQuizForm({...quizForm,description:e.target.value})} />
                        <input type="number" className="form-control mb-2" placeholder="Score minimum (%)" value={quizForm.passingScore} onChange={e=>setQuizForm({...quizForm,passingScore:parseInt(e.target.value)})} min="0" max="100" />
                        <button type="submit" className="btn btn-primary w-100">Créer le quiz</button>
                    </form></div>
                )}
            </div>
        </div>
    );
}
export default TrainerDashboard;