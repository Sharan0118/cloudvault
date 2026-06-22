/**
 * CloudVault – UI interactions
 * Theme toggle, drag-drop upload, share copy, animated counters
 */
document.addEventListener('DOMContentLoaded', function () {

    /* ===== Theme Toggle (localStorage) ===== */
    const themeToggle = document.getElementById('themeToggle');
    const savedTheme = localStorage.getItem('cloudvault-theme') || 'dark';
    document.documentElement.setAttribute('data-theme', savedTheme);

    if (themeToggle) {
        themeToggle.addEventListener('click', function () {
            const current = document.documentElement.getAttribute('data-theme') || 'dark';
            const next = current === 'dark' ? 'light' : 'dark';
            document.documentElement.setAttribute('data-theme', next);
            localStorage.setItem('cloudvault-theme', next);
        });
    }

    /* ===== Drag & Drop Upload ===== */
    const dropZone = document.getElementById('dropZone');
    const fileInput = document.getElementById('fileInput');
    const filePreview = document.getElementById('filePreview');
    const fileNameEl = document.getElementById('fileName');
    const clearFileBtn = document.getElementById('clearFile');
    const uploadBtn = document.getElementById('uploadBtn');
    const uploadForm = document.getElementById('uploadForm');

    if (dropZone && fileInput) {
        dropZone.addEventListener('click', function (e) {
            if (e.target !== clearFileBtn && !clearFileBtn?.contains(e.target)) fileInput.click();
        });

        fileInput.addEventListener('change', function () {
            if (fileInput.files.length > 0) showFilePreview(fileInput.files[0]);
        });

        ['dragenter', 'dragover'].forEach(function (ev) {
            dropZone.addEventListener(ev, function (e) {
                e.preventDefault(); e.stopPropagation();
                dropZone.classList.add('drag-over');
            });
        });

        ['dragleave', 'drop'].forEach(function (ev) {
            dropZone.addEventListener(ev, function (e) {
                e.preventDefault(); e.stopPropagation();
                dropZone.classList.remove('drag-over');
            });
        });

        dropZone.addEventListener('drop', function (e) {
            const files = e.dataTransfer.files;
            if (files.length > 0) {
                const dt = new DataTransfer();
                dt.items.add(files[0]);
                fileInput.files = dt.files;
                showFilePreview(files[0]);
            }
        });

        clearFileBtn?.addEventListener('click', function (e) {
            e.stopPropagation();
            clearFileSelection();
        });

        uploadForm?.addEventListener('submit', function () {
            if (uploadBtn) { uploadBtn.disabled = true; uploadBtn.textContent = 'Uploading...'; }
        });
    }

    function showFilePreview(file) {
        dropZone.querySelector('.drop-zone-content').style.display = 'none';
        filePreview?.classList.remove('hidden');
        if (fileNameEl) fileNameEl.textContent = file.name + ' (' + formatSize(file.size) + ')';
        if (uploadBtn) uploadBtn.disabled = false;
    }

    function clearFileSelection() {
        if (fileInput) fileInput.value = '';
        dropZone.querySelector('.drop-zone-content').style.display = 'block';
        filePreview?.classList.add('hidden');
        if (uploadBtn) uploadBtn.disabled = true;
    }

    function formatSize(bytes) {
        if (bytes < 1024) return bytes + ' B';
        if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
        return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
    }

    /* ===== Share Link Copy ===== */
    const toast = document.getElementById('toast');
    document.querySelectorAll('.btn-share').forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            e.preventDefault(); e.stopPropagation();
            const url = btn.getAttribute('data-share-url');
            if (url) copyToClipboard(url);
        });
    });

    function copyToClipboard(text) {
        if (navigator.clipboard?.writeText) {
            navigator.clipboard.writeText(text).then(showToast);
        } else {
            const ta = document.createElement('textarea');
            ta.value = text; ta.style.cssText = 'position:fixed;opacity:0';
            document.body.appendChild(ta); ta.select();
            document.execCommand('copy'); document.body.removeChild(ta);
            showToast();
        }
    }

    function showToast() {
        if (!toast) return;
        toast.classList.remove('hidden');
        setTimeout(() => toast.classList.add('hidden'), 3000);
    }

    /* ===== Animated Counters ===== */
    document.querySelectorAll('.counter[data-target]').forEach(function (el) {
        const target = parseInt(el.getAttribute('data-target'), 10) || 0;
        if (target === 0) return;
        let current = 0;
        const step = Math.max(1, Math.ceil(target / 30));
        const timer = setInterval(function () {
            current += step;
            if (current >= target) { current = target; clearInterval(timer); }
            el.textContent = current;
        }, 30);
    });

    /* ===== Scroll Animations ===== */
    const observer = new IntersectionObserver(function (entries) {
        entries.forEach(function (entry) {
            if (entry.isIntersecting) {
                entry.target.style.opacity = '1';
                entry.target.style.transform = 'translateY(0)';
            }
        });
    }, { threshold: 0.08, rootMargin: '0px 0px -40px 0px' });

    document.querySelectorAll('.feature-card, .stat-card, .arch-node').forEach(function (el, i) {
        el.style.opacity = '0';
        el.style.transform = 'translateY(20px)';
        el.style.transition = 'opacity 0.5s ease ' + (i * 0.06) + 's, transform 0.5s ease ' + (i * 0.06) + 's';
        observer.observe(el);
    });

    /* ===== Animate progress bars on scroll ===== */
    const healthSection = document.querySelector('.health-section');
    if (healthSection) {
        const healthObserver = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.querySelectorAll('.progress-fill').forEach(function (bar) {
                        const w = bar.style.width;
                        bar.style.width = '0';
                        requestAnimationFrame(function () { bar.style.width = w; });
                    });
                    healthObserver.unobserve(entry.target);
                }
            });
        }, { threshold: 0.3 });
        healthObserver.observe(healthSection);
    }
});
