$(document).ready(function() {
    const API_BASE = '/api/tasks';
    let currentFilter = 'all';

    // Display today's date
    displayTodayDate();

    // Load tasks on page load
    loadTasks();

    // Show task count
    updateTaskCounts();

    // Add Task Button
    $('#add-task-btn').click(function() {
        openTaskModal();
    });

    // Close Modal
    $('.close-modal, #cancel-task').click(function() {
        closeTaskModal();
    });

    // Click outside modal to close
    $('#task-modal').click(function(e) {
        if ($(e.target).is('#task-modal')) {
            closeTaskModal();
        }
    });

    // Task Form Submit
    $('#task-form').submit(function(e) {
        e.preventDefault();
        saveTask();
    });

    // Delete Task
    $(document).on('click', '.delete-task', function(e) {
        e.stopPropagation();
        const taskId = $(this).data('id');
        deleteTask(taskId);
    });

    // Edit Task
    $(document).on('click', '.edit-task', function(e) {
        e.stopPropagation();
        const taskId = $(this).data('id');
        editTask(taskId);
    });

    // Complete Task Checkbox
    $(document).on('change', '.task-complete-checkbox', function() {
        const taskId = $(this).data('id');
        const isCompleted = $(this).is(':checked');
        
        if (isCompleted) {
            markTaskComplete(taskId);
        } else {
            updateTaskStatus(taskId, 'PENDING');
        }
    });

    // Filter Navigation
    // $('.nav-item').click(function(e) {
    //     e.preventDefault();
    //     $('.nav-item').removeClass('active');
    //     $(this).addClass('active');
        
    //     const filter = $(this).data('filter');
    //     currentFilter = filter || 'all';
        
    //     if (filter === 'all') {
    //         window.location.href = '/';
    //     } else if (filter === 'due-today') {
    //         window.location.href = '/filter?filter=due-today';
    //     } else if (filter === 'COMPLETED') {
    //         window.location.href = '/filter?status=COMPLETED';
    //     } else {
    //         window.location.href = '/';
    //     }
    // });
    // Filter Navigation (AJAX-based)
// Filter Navigation
// Filter Navigation (AJAX version - no reloads)
    $('.nav-item').click(function(e) {
        e.preventDefault();
        $('.nav-item').removeClass('active');
        $(this).addClass('active');

        const filter = $(this).data('filter');
        currentFilter = filter || 'all';

        if (filter === 'all') {
            loadTasks();
        } else if (filter === 'due-today') {
            filterTasks('due-today');
        } else if (filter === 'COMPLETED') {
            filterTasks('COMPLETED');
        }
    });




    // Profile Dropdown Toggle
    $('#profile-button').click(function(e) {
        e.stopPropagation();
        $(this).toggleClass('active');
        $('#profile-dropdown').toggleClass('show');
    });

    // Close dropdown when clicking outside
    $(document).click(function(e) {
        if (!$(e.target).closest('.sidebar-profile').length) {
            $('#profile-button').removeClass('active');
            $('#profile-dropdown').removeClass('show');
        }
    });

    // Set minimum date to today (IST) for date input
    function setMinDate() {
        const now = new Date();
        // Convert to IST (UTC+5:30)
        const istOffset = 5.5 * 60 * 60 * 1000;
        const istTime = new Date(now.getTime() + istOffset);
        const todayIST = new Date(istTime.getUTCFullYear(), istTime.getUTCMonth(), istTime.getUTCDate());
        const minDate = todayIST.toISOString().split('T')[0];
        $('#task-due-date').attr('min', minDate);
    }

    // Initialize min date on page load
    setMinDate();

    // Initialize jQuery UI components
    initializeJQueryUI();

    // Functions
    function loadTasks() {
        $.ajax({
            url: API_BASE,
            method: 'GET',
            success: function(tasks) {
                renderTasks(tasks);
                updateTaskCounts();
            },
            error: function(xhr) {
                showMessage('Error loading tasks', 'error');
            }
        });
    }

    function renderTasks(tasks) {
        const taskList = $('#task-list');
        taskList.empty();

        if (tasks.length === 0) {
            taskList.html('<div class="empty-state"><p>No tasks yet. Click "Add Task" to create your first task!</p></div>');
            return;
        }

        tasks.forEach(task => {
            const taskItem = createTaskElement(task);
            taskList.append(taskItem);
        });
    }

    function createTaskElement(task) {
        const isCompleted = task.status === 'COMPLETED';
        const dueDate = task.dueDate ? formatDate(task.dueDate) : '';
        
        return $(`
            <div class="task-item ${isCompleted ? 'completed' : ''}" data-id="${task.id}">
                <div class="task-checkbox">
                    <input type="checkbox" ${isCompleted ? 'checked' : ''} 
                           data-id="${task.id}" class="task-complete-checkbox">
                </div>
                <div class="task-content">
                    <div class="task-header">
                        <h3 class="task-title">${escapeHtml(task.title)}</h3>
                        <div class="task-actions">
                            <button class="btn-icon edit-task" data-id="${task.id}" title="Edit">✏️</button>
                            <button class="btn-icon delete-task" data-id="${task.id}" title="Delete">🗑️</button>
                        </div>
                    </div>
                    <p class="task-description">${escapeHtml(task.description || 'No description')}</p>
                    <div class="task-footer">
                        <span class="task-status status-${task.status.toLowerCase()}">${task.status}</span>
                        ${dueDate ? `<span class="task-due-date">${dueDate}</span>` : ''}
                    </div>
                </div>
            </div>
        `);
    }

    function openTaskModal(task = null) {
        $('#modal-title').text(task ? 'Edit Task' : 'Add New Task');
        $('#task-form')[0].reset();
        $('#task-id').val('');
        
        // Set minimum date
        setMinDate();
        
        // Destroy existing selectmenu if it exists
        if ($('#task-status').hasClass('ui-selectmenu-button')) {
            $('#task-status').selectmenu('destroy');
        }
        
        if (task) {
            $('#task-id').val(task.id);
            $('#task-title').val(task.title);
            $('#task-description').val(task.description || '');
            $('#task-due-date').val(task.dueDate || '');
            $('#task-status').val(task.status || 'PENDING');
        } else {
            $('#task-status').val('PENDING');
        }
        
        // Initialize selectmenu after modal is shown
        setTimeout(function() {
            $('#task-status').selectmenu({
                classes: {
                    "ui-selectmenu-menu": "custom-selectmenu"
                }
            });
            // Ensure z-index is set
            $('.ui-selectmenu-menu').css('z-index', '10001');
        }, 100);
        
        $('#task-modal').addClass('show');
    }

    function closeTaskModal() {
        $('#task-modal').removeClass('show');
    }

    function saveTask() {
        const taskId = $('#task-id').val();
        const taskData = {
            title: $('#task-title').val(),
            description: $('#task-description').val(),
            dueDate: $('#task-due-date').val(),
            status: $('#task-status').val()
        };

        const url = taskId ? `${API_BASE}/${taskId}` : API_BASE;
        const method = taskId ? 'PUT' : 'POST';

        $.ajax({
            url: url,
            method: method,
            contentType: 'application/json',
            data: JSON.stringify(taskData),
            success: function(task) {
                showMessage(taskId ? 'Task updated successfully!' : 'Task created successfully!', 'success');
                closeTaskModal();
                loadTasks();
            },
            error: function(xhr) {
                const error = xhr.responseJSON || { error: 'An error occurred' };
                showMessage(error.error || JSON.stringify(error), 'error');
            }
        });
    }

    function editTask(taskId) {
        $.ajax({
            url: `${API_BASE}/${taskId}`,
            method: 'GET',
            success: function(task) {
                openTaskModal(task);
            },
            error: function(xhr) {
                showMessage('Error loading task', 'error');
            }
        });
    }

    function deleteTask(taskId) {
        if (!confirm('Are you sure you want to delete this task?')) {
            return;
        }

        $.ajax({
            url: `${API_BASE}/${taskId}`,
            method: 'DELETE',
            success: function() {
                showMessage('Task deleted successfully!', 'success');
                loadTasks();
            },
            error: function(xhr) {
                const error = xhr.responseJSON || { error: 'An error occurred' };
                showMessage(error.error || 'Error deleting task', 'error');
            }
        });
    }

    function markTaskComplete(taskId) {
        $.ajax({
            url: `${API_BASE}/${taskId}/complete`,
            method: 'PATCH',
            success: function(task) {
                showMessage('Task marked as complete!', 'success');
                loadTasks();
            },
            error: function(xhr) {
                const error = xhr.responseJSON || { error: 'An error occurred' };
                showMessage(error.error || 'Error updating task', 'error');
            }
        });
    }

    function updateTaskStatus(taskId, status) {
        $.ajax({
            url: `${API_BASE}/${taskId}`,
            method: 'PUT',
            contentType: 'application/json',
            data: JSON.stringify({ status: status }),
            success: function(task) {
                loadTasks();
            },
            error: function(xhr) {
                showMessage('Error updating task status', 'error');
            }
        });
    }

    function updateTaskCounts() {
        $.ajax({
            url: API_BASE,
            method: 'GET',
            success: function(tasks) {
                const today = new Date();
                const yyyy = today.getFullYear();
                const mm = String(today.getMonth() + 1).padStart(2, '0');
                const dd = String(today.getDate()).padStart(2, '0');
                const todayStr = `${yyyy}-${mm}-${dd}`; // same format as backend

                const dueToday = tasks.filter(t =>
                    t.dueDate === todayStr &&
                    (t.status === 'PENDING' || t.status === 'IN_PROGRESS')
                ).length;

                const counts = {
                    all: tasks.length,
                    dueToday: dueToday,
                    COMPLETED: tasks.filter(t => t.status === 'COMPLETED').length
                };

                $('#count-all').text(counts.all);
                $('#count-due-today').text(counts.dueToday);
                $('#count-completed').text(counts.COMPLETED);
            }
        });
    }


    function showMessage(message, type) {
        const messageContainer = $('#message-container');
        const messageDiv = $(`<div class="message message-${type}">${escapeHtml(message)}</div>`);
        
        messageContainer.html(messageDiv);
        
        setTimeout(function() {
            messageDiv.fadeOut(function() {
                $(this).remove();
            });
        }, 3000);
    }

    function formatDate(dateString) {
        const date = new Date(dateString);
        const options = { year: 'numeric', month: 'short', day: 'numeric' };
        return date.toLocaleDateString('en-US', options);
    }

    function escapeHtml(text) {
        const map = {
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#039;'
        };
        return text ? text.replace(/[&<>"']/g, m => map[m]) : '';
    }

    function displayTodayDate() {
        // Get today's date in IST
        const now = new Date();
        const istOffset = 5.5 * 60 * 60 * 1000;
        const istTime = new Date(now.getTime() + istOffset);
        
        const options = { 
            weekday: 'long', 
            year: 'numeric', 
            month: 'long', 
            day: 'numeric',
            timeZone: 'Asia/Kolkata'
        };
        
        const dateStr = istTime.toLocaleDateString('en-IN', options);
        $('#today-date').text(dateStr);
    }

    function filterTasks(filter) {
        $.ajax({
            url: API_BASE,
            method: 'GET',
            success: function(tasks) {
                let filteredTasks = tasks;

                if (filter === 'due-today') {
                    const now = new Date();
                    const istOffset = 5.5 * 60 * 60 * 1000;
                    const istTime = new Date(now.getTime() + istOffset);
                    const todayStr = istTime.toISOString().split('T')[0];

                    filteredTasks = tasks.filter(t =>
                        t.dueDate === todayStr &&
                        (t.status === 'PENDING' || t.status === 'IN_PROGRESS')
                    );
                } else if (filter === 'COMPLETED') {
                    filteredTasks = tasks.filter(t => t.status === 'COMPLETED');
                }

                renderTasks(filteredTasks);
                updateTaskCounts();
            },
            error: function() {
                showMessage('Error filtering tasks', 'error');
            }
        });
    }



    function initializeJQueryUI() {
        // Initialize buttons with jQuery UI
        $('.ui-button').button();
        
        // Initialize select dropdown with proper z-index
        if ($('#task-status').length) {
            $('#task-status').selectmenu({
                classes: {
                    "ui-selectmenu-menu": "custom-selectmenu"
                }
            });
            
            // Fix z-index when modal is open
            $('#task-status').on('selectmenuopen', function() {
                $('.ui-selectmenu-menu').css('z-index', '10001');
            });
        }


        // Style task action buttons
        $('.btn-icon').each(function() {
            $(this).button({
                text: false,
                icons: {
                    primary: null
                }
            });
        });

        // Re-initialize buttons after dynamic content is loaded
        $(document).on('DOMNodeInserted', function() {
            $('.ui-button:not(.ui-button-processed)').button().addClass('ui-button-processed');
        });
    }
});


