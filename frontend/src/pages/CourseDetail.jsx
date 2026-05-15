import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import api from '../services/api';

function CourseDetail() {
    const { id } = useParams();
    const [course, setCourse] = useState(null);
    const [lessons, setLessons] = useState([]);
    const [isEnrolled, setIsEnrolled] = useState(false);
    const [quiz, setQuiz] = useState(null);
    const [quizAnswers, setQuizAnswers] = useState({});
    const [quizResult, setQuizResult] = useState(null);
    const [lessonProgress, setLessonProgress] = useState({});
    const role = localStorage.getItem('role');
    const token = localStorage.getItem('token');

    useEffect(() => {
        api.get(`/courses/${id}`).then(res => {
            setCourse(res.data.course);
            setLessons(res.data.lessons || []);
        }).catch(console.error);
        if (token && role === 'STUDENT') {
            api.get('/enrollments/my').then(res => {
                const enrolled = res.data.some(e => e.course.id === parseInt(id));
                setIsEnrolled(enrolled);
            }).catch(()=>{});
            api.get(`/quizzes/courses/${id}`).then(res => {
                if (res.data.hasQuiz) setQuiz(res.data.quiz);
            }).catch(()=>{});
        }
    }, [id, token, role]);

    const markComplete = async (lessonId) => {
        try {
            await api.post(`/progress/lessons/${lessonId}/complete`);
            setLessonProgress(prev => ({ ...prev, [lessonId]: true }));
            alert('Leçon terminée !');
        } catch (err) { alert('Erreur'); }
    };

    const submitQuiz = async () => {
        const answers = Object.values(quizAnswers);
        if (answers.length !== quiz.questions?.length) return alert('Répondez à toutes les questions');
        try {
            const res = await api.post(`/quizzes/courses/${id}/submit`, { answers });
            setQuizResult(res.data);
        } catch (err) { alert('Erreur'); }
    };

    const downloadCert = async () => {
        try {
            const res = await api.get(`/certificates/${id}`, { responseType: 'blob' });
            const url = window.URL.createObjectURL(new Blob([res.data]));
            const a = document.createElement('a');
            a.href = url;
            a.download = `certificat-${course.title}.pdf`;
            a.click();
        } catch (err) { alert(err.response?.data?.error); }
    };

    if (!course) return <div className="container mt-5">Chargement...</div>;

    const hasAccess = role !== 'STUDENT' || (role === 'STUDENT' && isEnrolled);

    return (
        <div className="container mt-4">
            <h1>{course.title}</h1>
            <p className="text-muted">Formateur : {course.trainer?.username} | Durée : {course.duration}h</p>
            <div className="card mb-4 p-3"><p>{course.description}</p></div>

            {role === 'STUDENT' && !isEnrolled && <button onClick={() => api.post(`/enrollments/${id}`).then(()=>window.location.reload())} className="btn btn-success mb-4">S'inscrire</button>}
            {role === 'STUDENT' && isEnrolled && <div className="alert alert-info">Vous êtes inscrit.</div>}

            {hasAccess ? (
                <>
                    <h3>Leçons ({lessons.length})</h3>
                    {lessons.map(lesson => (
                        <div key={lesson.id} className="lesson-item">
                            <div className="d-flex justify-content-between align-items-center">
                                <div><strong>{lesson.orderIndex}. {lesson.title}</strong> {lesson.contentType === 'VIDEO' && '🎥'} {lesson.contentType === 'PDF' && '📄'}</div>
                                {role === 'STUDENT' && isEnrolled && (
                                    lessonProgress[lesson.id] ? <span className="badge bg-success">✓ Terminé</span> :
                                        <button className="btn btn-sm btn-outline-success" onClick={() => markComplete(lesson.id)}>✔️ Terminer</button>
                                )}
                            </div>
                            {lesson.contentType === 'VIDEO' && lesson.contentUrl && <div className="ratio ratio-16x9 mt-2"><iframe src={lesson.contentUrl} title={lesson.title} allowFullScreen></iframe></div>}
                            {lesson.contentType === 'PDF' && lesson.contentUrl && <a href={lesson.contentUrl} target="_blank" className="btn btn-sm btn-outline-primary mt-2">📄 Voir PDF</a>}
                            {lesson.contentType === 'TEXT' && <p className="mt-2">{lesson.content}</p>}
                        </div>
                    ))}
                    {quiz && !quizResult && (
                        <div className="dashboard-card mt-4 p-3">
                            <h4>{quiz.title}</h4>
                            <p>{quiz.description}</p>
                            {quiz.questions?.map((q, idx) => (
                                <div key={q.id} className="mb-3">
                                    <p><strong>{idx+1}. {q.question}</strong></p>
                                    {[1,2,3,4].map(opt => (
                                        <div className="form-check" key={opt}>
                                            <input className="form-check-input" type="radio" name={`q${idx}`} value={opt} onChange={() => setQuizAnswers({...quizAnswers, [idx]: opt})} />
                                            <label className="form-check-label">{q[`option${opt}`]}</label>
                                        </div>
                                    ))}
                                </div>
                            ))}
                            <button className="btn btn-primary" onClick={submitQuiz}>Soumettre</button>
                        </div>
                    )}
                    {quizResult && (
                        <div className={`alert ${quizResult.passed ? 'alert-success' : 'alert-danger'} mt-4`}>
                            Score: {quizResult.score}% – {quizResult.passed ? 'Félicitations !' : 'Réessayez'}
                            {quizResult.passed && <button className="btn btn-success ms-3" onClick={downloadCert}>🎓 Certificat</button>}
                        </div>
                    )}
                </>
            ) : (
                <div className="alert alert-warning">Vous devez être inscrit pour voir le contenu.</div>
            )}
        </div>
    );
}
export default CourseDetail;