
import { useState, useEffect } from 'react'
import './App.css'
import Auth from './components/Auth'
import {
  getMyWorkspaces,
  createWorkspace,
  getWorkspaceTasks,
  getWorkspaceMembers,
  getWorkspaceActivities
} from './services/api'

// Format activity timestamp
const formatActivityTime = (dateTime) => {
  if (!dateTime) return ''

  const activityDate = new Date(dateTime)

  if (Number.isNaN(activityDate.getTime())) return ''

  const seconds = Math.floor(
    (Date.now() - activityDate.getTime()) / 1000
  )

  if (seconds < 60) return 'Just now'

  const minutes = Math.floor(seconds / 60)

  if (minutes < 60) {
    return `${minutes} min${minutes === 1 ? '' : 's'} ago`
  }

  const hours = Math.floor(minutes / 60)

  if (hours < 24) {
    return `${hours} hour${hours === 1 ? '' : 's'} ago`
  }

  const days = Math.floor(hours / 24)

  if (days < 7) {
    return `${days} day${days === 1 ? '' : 's'} ago`
  }

  return activityDate.toLocaleDateString()
}

// Convert backend activity action into readable text
const getActivityLabel = (action) => {
  const labels = {
    TASK_CREATED: 'created a new task',
    TASK_UPDATED: 'updated task details',
    TASK_ASSIGNED: 'assigned a task',
    TASK_STATUS_CHANGED: 'changed task status',
    TASK_DELETED: 'deleted a task'
  }

  return labels[action] || 'performed an activity'
}

function App() {
  const [token, setToken] = useState(
    () => localStorage.getItem('team_os_token')
  )

  // Workspace states
  const [workspaces, setWorkspaces] = useState([])
  const [workspaceLoading, setWorkspaceLoading] = useState(false)
  const [workspaceError, setWorkspaceError] = useState('')

  // Create workspace states
  const [showWorkspaceForm, setShowWorkspaceForm] = useState(false)
  const [workspaceName, setWorkspaceName] = useState('')
  const [workspaceDescription, setWorkspaceDescription] = useState('')
  const [creatingWorkspace, setCreatingWorkspace] = useState(false)
  const [createWorkspaceError, setCreateWorkspaceError] = useState('')

  // Task states
  const [tasks, setTasks] = useState([])
  const [taskLoading, setTaskLoading] = useState(false)
  const [taskError, setTaskError] = useState('')
  const [selectedFilter, setSelectedFilter] = useState('ALL')

  // Team member states
  const [members, setMembers] = useState([])
  const [memberLoading, setMemberLoading] = useState(false)
  const [memberError, setMemberError] = useState('')

  // Activity states
  const [activities, setActivities] = useState([])
  const [activityLoading, setActivityLoading] = useState(false)
  const [activityError, setActivityError] = useState('')

  // Fetch workspaces
  useEffect(() => {
    if (!token) {
      setWorkspaces([])
      return
    }

    const fetchWorkspaces = async () => {
      setWorkspaceLoading(true)
      setWorkspaceError('')

      try {
        const data = await getMyWorkspaces()
        setWorkspaces(Array.isArray(data) ? data : [])
      } catch (error) {
        setWorkspaceError(error.message)
        setWorkspaces([])
      } finally {
        setWorkspaceLoading(false)
      }
    }

    fetchWorkspaces()
  }, [token])

  const currentWorkspace = workspaces[0]

  // Fetch workspace tasks
  useEffect(() => {
    if (!token || !currentWorkspace?.id) {
      setTasks([])
      return
    }

    let isActive = true

    const fetchTasks = async () => {
      setTaskLoading(true)
      setTaskError('')

      try {
        const data = await getWorkspaceTasks(currentWorkspace.id)

        if (isActive) {
          setTasks(Array.isArray(data) ? data : [])
        }
      } catch (error) {
        if (isActive) {
          setTaskError(error.message)
          setTasks([])
        }
      } finally {
        if (isActive) {
          setTaskLoading(false)
        }
      }
    }

    fetchTasks()

    return () => {
      isActive = false
    }
  }, [token, currentWorkspace?.id])

  // Fetch workspace members
  useEffect(() => {
    if (!token || !currentWorkspace?.id) {
      setMembers([])
      return
    }

    let isActive = true

    const fetchMembers = async () => {
      setMemberLoading(true)
      setMemberError('')

      try {
        const data = await getWorkspaceMembers(currentWorkspace.id)

        if (isActive) {
          setMembers(Array.isArray(data) ? data : [])
        }
      } catch (error) {
        if (isActive) {
          setMemberError(error.message)
          setMembers([])
        }
      } finally {
        if (isActive) {
          setMemberLoading(false)
        }
      }
    }

    fetchMembers()

    return () => {
      isActive = false
    }
  }, [token, currentWorkspace?.id])

  // Fetch real workspace activities
  useEffect(() => {
    if (!token || !currentWorkspace?.id) {
      setActivities([])
      return
    }

    let isActive = true

    const fetchActivities = async () => {
      setActivityLoading(true)
      setActivityError('')

      try {
        const data = await getWorkspaceActivities(currentWorkspace.id)

        if (isActive) {
          setActivities(Array.isArray(data) ? data : [])
        }
      } catch (error) {
        if (isActive) {
          setActivityError(error.message)
          setActivities([])
        }
      } finally {
        if (isActive) {
          setActivityLoading(false)
        }
      }
    }

    fetchActivities()

    return () => {
      isActive = false
    }
  }, [token, currentWorkspace?.id])

  // Filter tasks
  const filteredTasks = tasks.filter((task) => {
    if (selectedFilter === 'IN_PROGRESS') {
      return task.status === 'IN_PROGRESS'
    }

    if (selectedFilter === 'COMPLETED') {
      return task.status === 'COMPLETED'
    }

    return true
  })

  // Dynamic statistics
  const totalTasks = tasks.length

  const completedTasks = tasks.filter(
    (task) => task.status === 'COMPLETED'
  ).length

  const inProgressTasks = tasks.filter(
    (task) => task.status === 'IN_PROGRESS'
  ).length

  const totalMembers = members.length

  const stats = [
    {
      label: 'Total Tasks',
      value: totalTasks,
      change: 'Workspace total',
      icon: '▤'
    },
    {
      label: 'Completed',
      value: completedTasks,
      change: 'Completed tasks',
      icon: '✓'
    },
    {
      label: 'In Progress',
      value: inProgressTasks,
      change: 'Active tasks',
      icon: '◷'
    },
    {
      label: 'Team Members',
      value: totalMembers,
      change: 'Workspace members',
      icon: '♙'
    },
  ]

  // Create workspace
  const handleCreateWorkspace = async (e) => {
    e.preventDefault()

    if (!workspaceName.trim()) {
      setCreateWorkspaceError('Workspace name is required')
      return
    }

    setCreatingWorkspace(true)
    setCreateWorkspaceError('')

    try {
      const newWorkspace = await createWorkspace({
        name: workspaceName.trim(),
        description: workspaceDescription.trim()
      })

      setWorkspaces((prev) => [...prev, newWorkspace])
      setWorkspaceName('')
      setWorkspaceDescription('')
      setShowWorkspaceForm(false)

    } catch (error) {
      setCreateWorkspaceError(error.message)
    } finally {
      setCreatingWorkspace(false)
    }
  }

  const handleLogin = (newToken) => {
    localStorage.setItem('team_os_token', newToken)
    setToken(newToken)
  }

  const handleLogout = () => {
    localStorage.removeItem('team_os_token')
    setWorkspaces([])
    setTasks([])
    setMembers([])
    setActivities([])
    setWorkspaceError('')
    setTaskError('')
    setMemberError('')
    setActivityError('')
    setSelectedFilter('ALL')
    setToken(null)
  }

  if (!token) {
    return <Auth onLogin={handleLogin} />
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-icon">A</div>
          <span>AI-Team<span className="brand-light">OS</span></span>
        </div>

        <div className="workspace-label">WORKSPACE</div>

        <div className="workspace-switch">
          <div className="workspace-avatar">
            {currentWorkspace?.name?.charAt(0)?.toUpperCase() || 'T'}
          </div>

          <div>
            <strong>
              {workspaceLoading
                ? 'Loading workspace...'
                : currentWorkspace?.name || 'No workspace yet'}
            </strong>

            <small>
              {currentWorkspace?.ownerName || 'Create your first workspace'}
            </small>
          </div>

          <span className="switch-arrow">⌄</span>
        </div>

        {workspaceError && (
          <p className="workspace-error">{workspaceError}</p>
        )}

        <div className="nav-label">MENU</div>

        <nav className="navigation">
          <a className="nav-item active" href="#dashboard">
            <span>▦</span> Dashboard
          </a>
          <a className="nav-item" href="#tasks">
            <span>☷</span> My Tasks
          </a>
          <a className="nav-item" href="#projects">
            <span>◫</span> Projects
          </a>
          <a className="nav-item" href="#team">
            <span>♙</span> Team Members
          </a>
          <a className="nav-item" href="#analytics">
            <span>◩</span> Analytics
          </a>
        </nav>

        <div className="sidebar-bottom">
          <div className="upgrade-card">
            <div className="upgrade-icon">✦</div>
            <strong>Work smarter with AI</strong>
            <p>Make teamwork simpler and faster.</p>
            <button>Explore AI features ↗</button>
          </div>

          <div className="profile">
            <div className="profile-avatar">A</div>
            <div>
              <strong>Asmita Rathod</strong>
              <small>Workspace Owner</small>
            </div>

            <button
              className="text-button"
              onClick={handleLogout}
              title="Logout"
            >
              Logout
            </button>
          </div>
        </div>
      </aside>

      <main className="main-content" id="dashboard">
        <header className="topbar">
          <div className="breadcrumb">
            Workspace <span>/</span> Dashboard
          </div>

          <div className="top-actions">
            <button className="icon-button" aria-label="Search">⌕</button>
            <button className="icon-button" aria-label="Notifications">♧</button>
            <div className="top-avatar">A</div>
          </div>
        </header>

        <div className="dashboard-content">

          {/* Create Workspace Form */}
          {showWorkspaceForm && (
            <div className="panel workspace-form-panel">
              <div className="panel-heading">
                <div>
                  <h2>Create your workspace</h2>
                  <p>Give your team a place to collaborate.</p>
                </div>

                <button
                  className="text-button"
                  type="button"
                  onClick={() => setShowWorkspaceForm(false)}
                >
                  Cancel
                </button>
              </div>

              <form onSubmit={handleCreateWorkspace}>
                <label>Workspace name</label>

                <input
                  type="text"
                  placeholder="e.g. My Development Team"
                  value={workspaceName}
                  onChange={(e) => setWorkspaceName(e.target.value)}
                  maxLength={100}
                  required
                />

                <label>Description</label>

                <textarea
                  placeholder="What is this workspace for?"
                  value={workspaceDescription}
                  onChange={(e) => setWorkspaceDescription(e.target.value)}
                  rows={3}
                />

                {createWorkspaceError && (
                  <p className="workspace-error">
                    {createWorkspaceError}
                  </p>
                )}

                <button
                  type="submit"
                  className="primary-button"
                  disabled={creatingWorkspace}
                >
                  {creatingWorkspace
                    ? 'Creating...'
                    : 'Create workspace'}
                </button>
              </form>
            </div>
          )}

          {/* Welcome Section */}
          <section className="welcome-row">
            <div>
              <div className="eyebrow">
                <span className="live-dot"></span>
                YOUR WORKSPACE AT A GLANCE
              </div>

              <h1>Good to see you, Asmita <span>✦</span></h1>
              <p>Here's what's happening with your team today.</p>
            </div>

            <button
              className="primary-button"
              onClick={() => setShowWorkspaceForm(true)}
            >
              ＋ Create workspace
            </button>
          </section>

          {/* Dynamic Statistics */}
          <section className="stats-grid">
            {stats.map((stat) => (
              <article className="stat-card" key={stat.label}>
                <div className="stat-top">
                  <span>{stat.label}</span>
                  <span className="stat-icon">{stat.icon}</span>
                </div>

                <div className="stat-bottom">
                  <strong>
                    {stat.label === 'Team Members' && memberLoading
                      ? '...'
                      : taskLoading && stat.label !== 'Team Members'
                        ? '...'
                        : stat.value}
                  </strong>
                  <span className="stat-change">{stat.change}</span>
                </div>

                {stat.label === 'Team Members' && memberError && (
                  <small className="workspace-error">{memberError}</small>
                )}
              </article>
            ))}
          </section>

          {/* Task and Activity Overview */}
          <section className="overview-grid">

            <article className="panel task-panel" id="tasks">
              <div className="panel-heading">
                <div>
                  <h2>Task overview</h2>
                  <p>Keep track of what your team is working on.</p>
                </div>

                <button className="text-button">View all ↗</button>
              </div>

              {/* Task Filters */}
              <div className="task-filters">
                <button
                  className={selectedFilter === 'ALL' ? 'filter-active' : ''}
                  onClick={() => setSelectedFilter('ALL')}
                >
                  All tasks
                </button>

                <button
                  className={selectedFilter === 'IN_PROGRESS' ? 'filter-active' : ''}
                  onClick={() => setSelectedFilter('IN_PROGRESS')}
                >
                  In progress
                </button>

                <button
                  className={selectedFilter === 'COMPLETED' ? 'filter-active' : ''}
                  onClick={() => setSelectedFilter('COMPLETED')}
                >
                  Completed
                </button>
              </div>

              <div className="task-list">

                {taskLoading && (
                  <p className="task-message">Loading tasks...</p>
                )}

                {!taskLoading && taskError && (
                  <p className="workspace-error">{taskError}</p>
                )}

                {!taskLoading && !taskError && filteredTasks.length === 0 && (
                  <p className="task-message">
                    No tasks found in this category.
                  </p>
                )}

                {!taskLoading && !taskError && filteredTasks.map((task) => {
                  const statusLabel =
                    task.status === 'TODO'
                      ? 'To Do'
                      : task.status === 'IN_PROGRESS'
                        ? 'In Progress'
                        : task.status === 'COMPLETED'
                          ? 'Completed'
                          : task.status || 'Unknown'

                  const statusClass =
                    task.status === 'TODO'
                      ? 'to-do'
                      : (task.status || '').toLowerCase().replace('_', '-')

                  const priorityClass =
                    (task.priority || 'MEDIUM').toLowerCase()

                  return (
                    <div className="task-row" key={task.id}>
                      <div className="task-check">✓</div>

                      <div className="task-info">
                        <strong>{task.title}</strong>
                        <small>
                          {task.description || 'Workspace task'}
                        </small>
                      </div>

                      <span className={`priority ${priorityClass}`}>
                        {task.priority || 'MEDIUM'}
                      </span>

                      <span className={`status ${statusClass}`}>
                        {statusLabel}
                      </span>
                    </div>
                  )
                })}

              </div>
            </article>

            {/* Real Team Activity */}
            <article className="panel activity-panel">
              <div className="panel-heading">
                <div>
                  <h2>Team activity</h2>
                  <p>Latest workspace updates.</p>
                </div>

                <span className="activity-menu">•••</span>
              </div>

              <div className="activity-list">

                {activityLoading && (
                  <p className="task-message">
                    Loading activities...
                  </p>
                )}

                {!activityLoading && activityError && (
                  <p className="workspace-error">
                    {activityError}
                  </p>
                )}

                {!activityLoading &&
                  !activityError &&
                  activities.length === 0 && (
                    <p className="task-message">
                      No activities yet. Task updates will appear here.
                    </p>
                  )}

                {!activityLoading &&
                  !activityError &&
                  activities.map((activity) => {
                    const avatarColors = [
                      'purple',
                      'blue',
                      'orange'
                    ]

                    const colorIndex =
                      (activity.id || 0) % avatarColors.length

                    const performerName =
                      activity.performedBy || 'Team member'

                    return (
                      <div className="activity-item" key={activity.id}>
                        <div
                          className={`activity-avatar ${avatarColors[colorIndex]}`}
                        >
                          {performerName.charAt(0).toUpperCase()}
                        </div>

                        <div>
                          <strong>{performerName}</strong>

                          <p>
                            {getActivityLabel(activity.action)}
                          </p>

                          <small>
                             {activity.description
                             ?.replace(`${performerName} `, '')
                         || 'Workspace activity'}
                          </small>

                          <time>
                            {formatActivityTime(activity.createdAt)}
                          </time>
                        </div>
                      </div>
                    )
                  })}

              </div>

              <button className="activity-link">
                Latest workspace activity →
              </button>
            </article>

          </section>

          <footer className="dashboard-footer">
            <span>© 2027 AI-TeamOS</span>
            <span>
              Built for better teamwork
              <span className="footer-star"> ✦</span>
            </span>
          </footer>

        </div>
      </main>
    </div>
  )
}

export default App
