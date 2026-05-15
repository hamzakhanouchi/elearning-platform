import React, { useState, useEffect } from 'react';
import api from '../services/api';

function StudentDashboard() {
    const [enrollments, setEnrollments] = useState([]);
    const [lessonProgress, setLessonProgress] = useState({});
    const [loading, setLoading] = useState(true);
    const [activeTab, setActiveTab] = useState('courses');

    useEffect(() => {
        api.get('/enrollments/my')
            .then(res => {
                setEnrollments(res.data);
                const progress = {};
                res.data.forEach(enr => {
                    enr.course.lessons?.forEach(lesson => { progress[lesson.id] = false; });
                });
                setLessonProgress(progress);
            })
            .catch(console.error)
            .finally(() => setLoading(false));
    }, []);

    const markLessonAsCompleted = async (lessonId) => {
        try {
            await api.post(`/progress/lessons/${lessonId}/complete`);
            setLessonProgress(prev => ({ ...prev, [lessonId]: true }));
            const res = await api.get('/enrollments/my');
            setEnrollments(res.data);
        } catch (err) { alert('Erreur'); }
    };

    const downloadCertificate = (courseId, courseTitle) => {
        api.get(`/certificates/${courseId}`, { responseType: 'blob' })
            .then(res => {
                const url = window.URL.createObjectURL(new Blob([res.data]));
                const link = document.createElement('a');
                link.href = url;
                link.download = `certificat-${courseTitle.replace(/\s/g, '-')}.pdf`;
                link.click();
                link.remove();
            })
            .catch(err => alert(err.response?.data?.error));
    };

    const completedCourses = enrollments.filter(e => e.completed).length;
    const totalProgress = enrollments.reduce((sum, e) => sum + (e.progress || 0), 0) / (enrollments.length || 1);
    const inProgressCourses = enrollments.filter(e => e.progress > 0 && e.progress < 100).length;

    if (loading) return (
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '60vh' }}>
            <div className="spinner-border text-primary" role="status" />
        </div>
    );

    const tabs = [
        { id: 'courses', label: '📚 Mes cours', count: enrollments.length },
        { id: 'stats', label: '📊 Statistiques', count: null },
        { id: 'certificates', label: '🎓 Certificats', count: completedCourses },
    ];

    return (
        <div>
            {/* Header */}
            <div className="dashboard-header">
                <div className="container">
                    <div className="row align-items-center">
                        <div className="col-md-8">
                            <p style={{ color: 'var(--violet-light)', fontWeight: 600, fontSize: '0.85rem', marginBottom: '0.3rem', letterSpacing: '0.03em' }}>
                                Bonjour 👋
                            </p>
                            <h1 className="greeting-text">
                                {localStorage.getItem('username')}
                            </h1>
                            <p className="subtitle-text">Continuez votre apprentissage</p>
                        </div>
                        <div className="col-md-4 mt-3 mt-md-0">
                            <div className="dashboard-stats-card">
                                <div className="stat-number">{completedCourses}</div>
                                <div className="stat-label">Cours complétés</div>
                                <div className="progress-modern mt-3 mb-1">
                                    <div className="progress-bar" style={{ width: `${Math.round(totalProgress)}%` }} />
                                </div>
                                <div style={{ fontSize: '0.78rem', color: 'rgba(255,255,255,0.5)' }}>
                                    Progression globale : {Math.round(totalProgress)}%
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div className="container">
                {/* Tabs */}
                <ul className="nav nav-tabs mb-4">
                    {tabs.map(tab => (
                        <li className="nav-item" key={tab.id}>
                            <button
                                className={`nav-link ${activeTab === tab.id ? 'active' : ''}`}
                                onClick={() => setActiveTab(tab.id)}
                            >
                                {tab.label}
                                {tab.count !== null && (
                                    <span style={{
                                        marginLeft: '0.4rem',
                                        background: activeTab === tab.id ? 'rgba(255,255,255,0.2)' : 'var(--glass)',
                                        padding: '0.1rem 0.5rem',
                                        borderRadius: '99px',
                                        fontSize: '0.72rem',
                                        fontWeight: 700,
                                    }}>{tab.count}</span>
                                )}
                            </button>
                        </li>
                    ))}
                </ul>

                {/* Courses Tab */}
                {activeTab === 'courses' && (
                    <div className="row">
                        {enrollments.length === 0 && (
                            <div className="col-12">
                                <div className="dashboard-card" style={{ textAlign: 'center', padding: '3rem' }}>
                                    <div style={{ fontSize: '3rem', marginBottom: '1rem' }}>📚</div>
                                    <h5>Aucun cours inscrit</h5>
                                    <p style={{ color: 'var(--text-3)' }}>Explorez notre catalogue pour commencer à apprendre.</p>
                                    <a href="/courses" className="btn btn-primary mt-2">Voir les cours</a>
                                </div>
                            </div>
                        )}
                        {enrollments.map(enr => {
                            const totalLessons = enr.course.lessons?.length || 0;
                            const completedCount = enr.course.lessons?.filter(l => lessonProgress[l.id]).length || 0;
                            return (
                                <div key={enr.id} className="col-md-6 mb-4">
                                    <div className="dashboard-card h-100">
                                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.75rem' }}>
                                            <h5 style={{ marginBottom: 0 }}>{enr.course.title}</h5>
                                            {enr.completed
                                                ? <span className="badge bg-success">✅ Complété</span>
                                                : enr.progress > 0
                                                    ? <span className="badge bg-warning">En cours</span>
                                                    : null
                                            }
                                        </div>
                                        <p style={{ color: 'var(--text-3)', fontSize: '0.85rem', marginBottom: '1rem' }}>
                                            {enr.course.description?.substring(0, 100)}
                                        </p>

                                        {/* Progress */}
                                        <div style={{ marginBottom: '1.2rem' }}>
                                            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.4rem' }}>
                                                <span style={{ fontSize: '0.8rem', color: 'var(--text-3)' }}>Progression</span>
                                                <span style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--violet-light)' }}>{enr.progress}%</span>
                                            </div>
                                            <div className="progress-modern">
                                                <div className="progress-bar" style={{ width: `${enr.progress}%` }} />
                                            </div>
                                            <div style={{ fontSize: '0.75rem', color: 'var(--text-3)', marginTop: '0.3rem' }}>
                                                {completedCount}/{totalLessons} leçons
                                            </div>
                                        </div>

                                        {/* Lessons */}
                                        {enr.course.lessons?.map(lesson => (
                                            <div key={lesson.id} className="lesson-item">
                                                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                                    <span style={{ fontSize: '0.88rem', color: 'var(--text-2)' }}>
                                                        {lesson.orderIndex}. {lesson.title}
                                                    </span>
                                                    {lessonProgress[lesson.id]
                                                        ? <span className="badge bg-success">✓</span>
                                                        : <button className="btn btn-sm btn-outline-primary" onClick={() => markLessonAsCompleted(lesson.id)}>
                                                            Terminer
                                                        </button>
                                                    }
                                                </div>
                                            </div>
                                        ))}

                                        {enr.completed && (
                                            <button
                                                className="btn btn-success w-100"
                                                style={{ marginTop: '1rem' }}
                                                onClick={() => downloadCertificate(enr.course.id, enr.course.title)}
                                            >
                                                🎓 Télécharger le certificat
                                            </button>
                                        )}
                                    </div>
                                </div>
                            );
                        })}
                    </div>
                )}

                {/* Stats Tab */}
                {activeTab === 'stats' && (
                    <div className="row g-3">
                        {[
                            { emoji: '📚', value: enrollments.length, label: 'Cours inscrits', color: 'var(--violet)' },
                            { emoji: '✅', value: completedCourses, label: 'Complétés', color: 'var(--green)' },
                            { emoji: '⏳', value: inProgressCourses, label: 'En cours', color: 'var(--cyan)' },
                            { emoji: '📈', value: `${Math.round(totalProgress)}%`, label: 'Progression globale', color: 'var(--amber)' },
                        ].map((stat, i) => (
                            <div key={i} className="col-md-3 col-6">
                                <div className="dashboard-card" style={{ textAlign: 'center', padding: '2rem 1rem' }}>
                                    <div style={{ fontSize: '2.2rem', marginBottom: '0.75rem' }}>{stat.emoji}</div>
                                    <div style={{
                                        fontFamily: 'Syne, sans-serif',
                                        fontSize: '2.2rem',
                                        fontWeight: 800,
                                        color: stat.color,
                                        lineHeight: 1,
                                        marginBottom: '0.3rem',
                                    }}>{stat.value}</div>
                                    <p style={{ color: 'var(--text-3)', fontSize: '0.82rem', margin: 0 }}>{stat.label}</p>
                                </div>
                            </div>
                        ))}
                    </div>
                )}

                {/* Certificates Tab */}
                {activeTab === 'certificates' && (
                    <div className="row">
                        {enrollments.filter(e => e.completed).length === 0 && (
                            <div className="col-12">
                                <div className="dashboard-card" style={{ textAlign: 'center', padding: '3rem' }}>
                                    <div style={{ fontSize: '3rem', marginBottom: '1rem' }}>🎓</div>
                                    <h5>Aucun certificat encore</h5>
                                    <p style={{ color: 'var(--text-3)' }}>Complétez un cours pour obtenir votre certificat.</p>
                                </div>
                            </div>
                        )}
                        {enrollments.filter(e => e.completed).map(enr => (
                            <div key={enr.id} className="col-md-6 mb-3">
                                <div className="dashboard-card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                    <div>
                                        <h6 style={{ marginBottom: '0.2rem' }}>{enr.course.title}</h6>
                                        <span className="badge bg-success">Complété</span>
                                    </div>
                                    <button
                                        className="btn btn-outline-primary btn-sm"
                                        onClick={() => downloadCertificate(enr.course.id, enr.course.title)}
                                    >
                                        📄 Télécharger
                                    </button>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
}

export default StudentDashboard;