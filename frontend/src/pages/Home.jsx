import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';

function Home() {
    const [courses, setCourses] = useState([]);
    useEffect(() => {
        api.get('/courses').then(res => setCourses(res.data.slice(0, 3))).catch(console.error);
    }, []);

    return (
        <div>
            {/* ── Hero ── */}
            <section style={{
                position: 'relative',
                padding: '6rem 0 5rem',
                overflow: 'hidden',
                textAlign: 'center',
            }}>
                {/* Decorative orbs */}
                <div style={{
                    position: 'absolute', top: '-60px', left: '50%', transform: 'translateX(-50%)',
                    width: '600px', height: '600px',
                    background: 'radial-gradient(circle, rgba(124,92,252,0.15) 0%, transparent 70%)',
                    pointerEvents: 'none',
                }} />
                <div style={{
                    position: 'absolute', bottom: '-40px', left: '10%',
                    width: '300px', height: '300px',
                    background: 'radial-gradient(circle, rgba(34,211,238,0.08) 0%, transparent 70%)',
                    pointerEvents: 'none',
                }} />

                <div className="container" style={{ position: 'relative', zIndex: 1 }}>
                    {/* Badge */}
                    <div style={{
                        display: 'inline-flex', alignItems: 'center', gap: '8px',
                        background: 'rgba(124,92,252,0.12)',
                        border: '1px solid rgba(124,92,252,0.3)',
                        borderRadius: '99px',
                        padding: '0.35rem 1rem',
                        fontSize: '0.8rem',
                        color: '#a78bfa',
                        fontWeight: 600,
                        letterSpacing: '0.04em',
                        textTransform: 'uppercase',
                        marginBottom: '1.5rem',
                    }}>
                        <span style={{
                            width: '6px', height: '6px', borderRadius: '50%',
                            background: '#22d3ee',
                            boxShadow: '0 0 8px rgba(34,211,238,0.8)',
                            animation: 'glow-pulse 2s ease-in-out infinite',
                            display: 'inline-block',
                        }} />
                        Plateforme e-learning nouvelle génération
                    </div>

                    <h1 className="display-4" style={{ marginBottom: '1.5rem' }}>
                        Apprenez.<br />Évoluez.<br />Réussissez.
                    </h1>

                    <p className="lead" style={{ maxWidth: '520px', margin: '0 auto 2.5rem' }}>
                        Formez-vous aux technologies modernes avec nos experts certifiés.
                        Des cours structurés, des quiz interactifs, des certificats reconnus.
                    </p>

                    <div style={{ display: 'flex', gap: '1rem', justifyContent: 'center', flexWrap: 'wrap' }}>
                        <Link to="/courses" className="btn btn-primary btn-lg">
                            Explorer les cours →
                        </Link>
                        <Link to="/register" className="btn btn-outline-light btn-lg">
                            Commencer gratuitement
                        </Link>
                    </div>

                    {/* Stats row */}
                    <div style={{
                        display: 'flex', gap: '2.5rem', justifyContent: 'center', flexWrap: 'wrap',
                        marginTop: '4rem', paddingTop: '3rem',
                        borderTop: '1px solid rgba(255,255,255,0.06)',
                    }}>
                        {[
                            { num: '500+', label: 'Étudiants actifs' },
                            { num: '48', label: 'Cours disponibles' },
                            { num: '96%', label: 'Taux de satisfaction' },
                        ].map((s, i) => (
                            <div key={i} style={{ textAlign: 'center' }}>
                                <div style={{
                                    fontFamily: 'Syne, sans-serif',
                                    fontSize: '2rem', fontWeight: 800,
                                    background: 'linear-gradient(135deg, #fff, #a78bfa)',
                                    WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent',
                                    backgroundClip: 'text',
                                }}>{s.num}</div>
                                <div style={{ color: 'var(--text-3)', fontSize: '0.82rem', marginTop: '0.2rem' }}>{s.label}</div>
                            </div>
                        ))}
                    </div>
                </div>
            </section>

            {/* ── Featured Courses ── */}
            <section style={{ padding: '3rem 0 5rem' }}>
                <div className="container">
                    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '2rem', flexWrap: 'wrap', gap: '1rem' }}>
                        <div>
                            <p style={{ color: 'var(--violet-light)', fontWeight: 600, fontSize: '0.82rem', textTransform: 'uppercase', letterSpacing: '0.08em', marginBottom: '0.3rem' }}>
                                À la une
                            </p>
                            <h2 style={{ margin: 0, fontFamily: 'Syne, sans-serif' }}>Derniers cours</h2>
                        </div>
                        <Link to="/courses" className="btn btn-outline-primary">Voir tout →</Link>
                    </div>

                    <div className="row">
                        {courses.map((course, i) => (
                            <div key={course.id} className="col-md-4 mb-4">
                                <div className="dashboard-card h-100" style={{
                                    animationDelay: `${i * 0.1}s`,
                                }}>
                                    {/* Color accent strip */}
                                    <div style={{
                                        height: '3px',
                                        borderRadius: '99px',
                                        background: i === 0
                                            ? 'linear-gradient(90deg, #7c5cfc, #22d3ee)'
                                            : i === 1
                                                ? 'linear-gradient(90deg, #22d3ee, #10b981)'
                                                : 'linear-gradient(90deg, #10b981, #7c5cfc)',
                                        marginBottom: '1.2rem',
                                    }} />
                                    <div className="card-body">
                                        <h5 className="card-title">{course.title}</h5>
                                        <p style={{ color: 'var(--text-3)', fontSize: '0.88rem', lineHeight: 1.6, marginBottom: '1.2rem' }}>
                                            {course.description?.substring(0, 100)}{course.description?.length > 100 ? '…' : ''}
                                        </p>
                                        <Link to={`/courses/${course.id}`} className="btn btn-outline-primary btn-sm">
                                            Voir le cours →
                                        </Link>
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                </div>
            </section>
        </div>
    );
}

export default Home;