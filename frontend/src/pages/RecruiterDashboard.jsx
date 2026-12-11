import { useEffect, useState } from 'react';

import {
    getAllJobs,
    createJob,
    updateJob,
    deleteJob
} from '../services/jobService';

import {
    getRecruiterApplications,
    updateApplicationStatus
} from '../services/applicationService';

import './RecruiterDashboard.css';

const initialJobForm = {
    title: '',
    companyName: '',
    description: '',
    location: '',
    employmentType: 'Full-time',
    salary: ''
};

function RecruiterDashboard() {
    const [jobs, setJobs] = useState([]);
    const [applications, setApplications] = useState([]);

    const [jobForm, setJobForm] = useState(initialJobForm);
    const [editingJobId, setEditingJobId] = useState(null);

    const [loading, setLoading] = useState(true);
    const [savingJob, setSavingJob] = useState(false);
    const [updatingApplication, setUpdatingApplication] = useState(null);

    const [error, setError] = useState('');
    const [message, setMessage] = useState('');

    useEffect(() => {
        loadRecruiterDashboard();
    }, []);

    const loadRecruiterDashboard = async () => {
        setLoading(true);
        setError('');

        const results = await Promise.allSettled([
            getAllJobs(),
            getRecruiterApplications()
        ]);

        if (results[0].status === 'fulfilled') {
            setJobs(Array.isArray(results[0].value) ? results[0].value : []);
        } else {
            setError('Unable to load job listings.');
        }

        if (results[1].status === 'fulfilled') {
            setApplications(Array.isArray(results[1].value) ? results[1].value : []);
        } else {
            setError('Unable to load recruiter applications.');
        }

        setLoading(false);
    };

    const refreshApplications = async () => {
        const data = await getRecruiterApplications();
        setApplications(Array.isArray(data) ? data : []);
    };

    const handleJobFormChange = (event) => {
        const { name, value } = event.target;

        setJobForm((previous) => ({
            ...previous,
            [name]: value
        }));
    };

    const resetJobForm = () => {
        setJobForm(initialJobForm);
        setEditingJobId(null);
    };

    const handleJobSubmit = async (event) => {
        event.preventDefault();

        try {
            setSavingJob(true);
            setError('');
            setMessage('');

            const payload = {
                ...jobForm,
                salary: Number(jobForm.salary)
            };

            if (editingJobId !== null) {
                await updateJob(editingJobId, payload);
                setMessage('Job updated successfully!');
            } else {
                await createJob(payload);
                setMessage('Job published successfully!');
            }

            resetJobForm();

            const updatedJobs = await getAllJobs();
            setJobs(Array.isArray(updatedJobs) ? updatedJobs : []);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to save the job. Please try again.'
            );
        } finally {
            setSavingJob(false);
        }
    };

    const handleEditJob = (job) => {
        setEditingJobId(job.id);

        setJobForm({
            title: job.title || '',
            companyName: job.companyName || '',
            description: job.description || '',
            location: job.location || '',
            employmentType: job.employmentType || 'Full-time',
            salary: job.salary ?? ''
        });

        setMessage('');
        setError('');

        document.getElementById('recruiter-job-form')?.scrollIntoView({
            behavior: 'smooth',
            block: 'start'
        });
    };

    const handleDeleteJob = async (jobId) => {
        const confirmed = window.confirm(
            'Are you sure you want to delete this job?'
        );

        if (!confirmed) return;

        try {
            setError('');
            setMessage('');

            await deleteJob(jobId);

            setJobs((previous) =>
                previous.filter((job) => job.id !== jobId)
            );

            setMessage('Job deleted successfully!');
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to delete this job.'
            );
        }
    };

    const handleApplicationStatus = async (applicationId, status) => {
        try {
            setUpdatingApplication(applicationId);
            setError('');
            setMessage('');

            await updateApplicationStatus(applicationId, status);
            await refreshApplications();

            setMessage(
                status === 'ACCEPTED'
                    ? 'Candidate accepted successfully!'
                    : 'Application rejected successfully!'
            );
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to update application status.'
            );
        } finally {
            setUpdatingApplication(null);
        }
    };

    const totalJobs = jobs.length;

    const activeJobs = jobs.filter(
        (job) => job.status?.toUpperCase() === 'ACTIVE'
    ).length;

    const acceptedApplications = applications.filter(
        (application) => application.status?.toUpperCase() === 'ACCEPTED'
    ).length;

    const pendingApplications = applications.filter(
        (application) => application.status?.toUpperCase() === 'PENDING'
    ).length;

    const getStatusClass = (status) => {
        const value = status?.toUpperCase();

        if (value === 'ACCEPTED') return 'recruiter-status-accepted';
        if (value === 'REJECTED') return 'recruiter-status-rejected';

        return 'recruiter-status-pending';
    };

    const formatDate = (date) => {
        if (!date) return 'Date unavailable';

        const parsedDate = new Date(date);

        if (Number.isNaN(parsedDate.getTime())) {
            return 'Date unavailable';
        }

        return parsedDate.toLocaleDateString('en-IN', {
            day: 'numeric',
            month: 'short',
            year: 'numeric'
        });
    };

    return (
        <main className="recruiter-dashboard">

            <section className="recruiter-welcome">
                <div>
                    <span className="recruiter-label">
                        RECRUITER PORTAL
                    </span>

                    <h1>Welcome to HireHub Recruiter!</h1>

                    <p>
                        Manage your job postings, review candidates
                        and find the right talent for your company.
                    </p>
                </div>
            </section>

            <section className="recruiter-stats">
                <div className="recruiter-stat-card">
                    <span className="recruiter-stat-icon">💼</span>
                    <h3>{loading ? '...' : totalJobs}</h3>
                    <p>Total Jobs</p>
                </div>

                <div className="recruiter-stat-card">
                    <span className="recruiter-stat-icon">🟢</span>
                    <h3>{loading ? '...' : activeJobs}</h3>
                    <p>Active Jobs</p>
                </div>

                <div className="recruiter-stat-card">
                    <span className="recruiter-stat-icon">📩</span>
                    <h3>{loading ? '...' : applications.length}</h3>
                    <p>Total Applications</p>
                </div>

                <div className="recruiter-stat-card">
                    <span className="recruiter-stat-icon">⭐</span>
                    <h3>{loading ? '...' : acceptedApplications}</h3>
                    <p>Accepted Candidates</p>
                </div>
            </section>

            {message && (
                <div className="recruiter-success">{message}</div>
            )}

            {error && (
                <div className="recruiter-error">{error}</div>
            )}

            <section
                className="recruiter-form-section"
                id="recruiter-job-form"
            >
                <div className="recruiter-section-heading">
                    <div>
                        <h2>
                            {editingJobId !== null
                                ? 'Edit Job Listing'
                                : 'Post a New Job'}
                        </h2>
                        <p>
                            Share a new opportunity with potential candidates.
                        </p>
                    </div>
                </div>

                <form
                    className="recruiter-job-form"
                    onSubmit={handleJobSubmit}
                >
                    <div className="recruiter-form-grid">
                        <div className="recruiter-form-group">
                            <label htmlFor="job-title">Job Title</label>
                            <input
                                id="job-title"
                                name="title"
                                type="text"
                                placeholder="e.g. Java Backend Developer"
                                value={jobForm.title}
                                onChange={handleJobFormChange}
                                required
                            />
                        </div>

                        <div className="recruiter-form-group">
                            <label htmlFor="job-company">Company Name</label>
                            <input
                                id="job-company"
                                name="companyName"
                                type="text"
                                placeholder="Enter company name"
                                value={jobForm.companyName}
                                onChange={handleJobFormChange}
                                required
                            />
                        </div>

                        <div className="recruiter-form-group">
                            <label htmlFor="job-location">Location</label>
                            <input
                                id="job-location"
                                name="location"
                                type="text"
                                placeholder="e.g. Mumbai"
                                value={jobForm.location}
                                onChange={handleJobFormChange}
                                required
                            />
                        </div>

                        <div className="recruiter-form-group">
                            <label htmlFor="job-type">Employment Type</label>
                            <select
                                id="job-type"
                                name="employmentType"
                                value={jobForm.employmentType}
                                onChange={handleJobFormChange}
                                required
                            >
                                <option value="Full-time">Full-time</option>
                                <option value="Part-time">Part-time</option>
                                <option value="Contract">Contract</option>
                                <option value="Internship">Internship</option>
                                <option value="Remote">Remote</option>
                            </select>
                        </div>

                        <div className="recruiter-form-group">
                            <label htmlFor="job-salary">Salary (INR)</label>
                            <input
                                id="job-salary"
                                name="salary"
                                type="number"
                                min="0"
                                placeholder="e.g. 600000"
                                value={jobForm.salary}
                                onChange={handleJobFormChange}
                                required
                            />
                        </div>

                        <div className="recruiter-form-group recruiter-full-width">
                            <label htmlFor="job-description">Job Description</label>
                            <textarea
                                id="job-description"
                                name="description"
                                rows="5"
                                placeholder="Describe the role, skills and responsibilities..."
                                value={jobForm.description}
                                onChange={handleJobFormChange}
                                required
                            />
                        </div>
                    </div>

                    <div className="recruiter-form-actions">
                        <button
                            type="submit"
                            className="recruiter-primary-button"
                            disabled={savingJob}
                        >
                            {savingJob
                                ? 'Saving...'
                                : editingJobId !== null
                                    ? 'Update Job'
                                    : 'Publish Job'}
                        </button>

                        {editingJobId !== null && (
                            <button
                                type="button"
                                className="recruiter-secondary-button"
                                onClick={resetJobForm}
                            >
                                Cancel Edit
                            </button>
                        )}
                    </div>
                </form>
            </section>{/* Manage Job Listings */}

            <section className="recruiter-jobs-section">
                <div className="recruiter-section-heading">
                    <div>
                        <h2>Manage Job Listings</h2>
                        <p>
                            View, edit and manage your job postings.
                        </p>
                    </div>
                </div>

                {loading ? (
                    <p className="recruiter-loading">Loading jobs...</p>
                ) : jobs.length === 0 ? (
                    <div className="recruiter-empty">
                        <h3>No jobs available</h3>
                        <p>Publish your first job using the form above.</p>
                    </div>
                ) : (
                    <div className="recruiter-jobs-list">
                        {jobs.map((job) => (
                            <article
                                className="recruiter-job-card"
                                key={job.id}
                            >
                                <div className="recruiter-job-info">
                                    <div className="recruiter-job-heading">
                                        <div>
                                            <h3>{job.title}</h3>
                                            <p>{job.companyName}</p>
                                        </div>

                                        <span className="recruiter-job-badge">
                                            {job.status || 'ACTIVE'}
                                        </span>
                                    </div>

                                    <p className="recruiter-job-description">
                                        {job.description}
                                    </p>

                                    <div className="recruiter-job-details">
                                        <span>📍 {job.location}</span>
                                        <span>💼 {job.employmentType}</span>
                                        <span>
                                            💰 ₹{Number(job.salary).toLocaleString('en-IN')}
                                        </span>
                                    </div>

                                    <span className="recruiter-job-owner">
                                        Recruiter: {job.recruiterName}
                                    </span>
                                </div>

                                <div className="recruiter-job-actions">
                                    <button
                                        type="button"
                                        className="recruiter-edit-button"
                                        onClick={() => handleEditJob(job)}
                                    >
                                        Edit
                                    </button>

                                    <button
                                        type="button"
                                        className="recruiter-delete-button"
                                        onClick={() => handleDeleteJob(job.id)}
                                    >
                                        Delete
                                    </button>
                                </div>
                            </article>
                        ))}
                    </div>
                )}
            </section>

            {/* Candidate Applications */}

            <section className="recruiter-applications-section">
                <div className="recruiter-section-heading">
                    <div>
                        <h2>Candidate Applications</h2>
                        <p>
                            Review applications and manage candidate decisions.
                        </p>
                    </div>
                </div>

                <div className="recruiter-pending-summary">
                    <strong>{pendingApplications}</strong>
                    <span>Applications awaiting your decision</span>
                </div>

                {loading ? (
                    <p className="recruiter-loading">
                        Loading applications...
                    </p>
                ) : applications.length === 0 ? (
                    <div className="recruiter-empty">
                        <h3>No applications received yet</h3>
                        <p>
                            Applications will appear here when candidates apply.
                        </p>
                    </div>
                ) : (
                    <div className="recruiter-applications-list">
                        {applications.map((application) => {
                            const status = application.status?.toUpperCase();

                            const isUpdating =
                                updatingApplication === application.applicationId;

                            return (
                                <article
                                    className="recruiter-application-card"
                                    key={application.applicationId}
                                >
                                    <div className="recruiter-candidate-info">
                                        <h3>{application.candidateName}</h3>

                                        <p>{application.candidateEmail}</p>

                                        <div className="recruiter-applied-job">
                                            <strong>
                                                {application.jobTitle}
                                            </strong>

                                            <span>
                                                {application.companyName}
                                            </span>
                                        </div>

                                        <span className="recruiter-applied-date">
                                            Applied on {formatDate(application.appliedAt)}
                                        </span>
                                    </div>

                                    <div className="recruiter-application-actions">
                                        <span className={getStatusClass(status)}>
                                            {status || 'PENDING'}
                                        </span>

                                        {status === 'PENDING' && (
                                            <div className="recruiter-decision-buttons">
                                                <button
                                                    type="button"
                                                    className="recruiter-accept-button"
                                                    disabled={isUpdating}
                                                    onClick={() =>
                                                        handleApplicationStatus(
                                                            application.applicationId,
                                                            'ACCEPTED'
                                                        )
                                                    }
                                                >
                                                    Accept
                                                </button>

                                                <button
                                                    type="button"
                                                    className="recruiter-reject-button"
                                                    disabled={isUpdating}
                                                    onClick={() =>
                                                        handleApplicationStatus(
                                                            application.applicationId,
                                                            'REJECTED'
                                                        )
                                                    }
                                                >
                                                    Reject
                                                </button>
                                            </div>
                                        )}

                                        {isUpdating && (
                                            <span className="recruiter-updating">
                                                Updating...
                                            </span>
                                        )}
                                    </div>
                                </article>
                            );
                        })}
                    </div>
                )}
            </section>

        </main>
    );
}

export default RecruiterDashboard;