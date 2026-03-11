
/* ══════════════════════════════════════════
   CinePortal – Main Script
   ══════════════════════════════════════════ */

// ── Active nav link ──────────────────────
function setActiveNav() {
  const path = location.pathname.split('/').pop() || 'index.html';
  document.querySelectorAll('.nav-link[data-page]').forEach(link => {
    link.classList.toggle('active-link', link.dataset.page === path);
  });
}
document.addEventListener('DOMContentLoaded', setActiveNav);

// ── Navbar solid on scroll ────────────────
window.addEventListener('scroll', () => {
  const nav = document.querySelector('.cinema-nav');
  if (!nav) return;
  nav.style.background = window.scrollY > 60
    ? 'rgba(10,10,15,0.98)'
    : 'rgba(10,10,15,0.95)';
});

// ── Scroll reveal ─────────────────────────
const revealObs = new IntersectionObserver(entries => {
  entries.forEach(e => { if (e.isIntersecting) e.target.classList.add('visible'); });
}, { threshold: 0.1 });
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('.reveal').forEach(el => revealObs.observe(el));
});

/* ══ REVIEWS MODULE ══════════════════════ */
const REVIEWS_KEY = 'cineportal_reviews';

const defaultReviews = [
  { name:'Arjun Sharma', movie:'Pathaan', rating:5, text:'Absolutely incredible action sequences! SRK is back with a bang. The stunts and cinematography are top-notch.', date:'Mar 8, 2024' },
  { name:'Priya Mehta', movie:'Animal', rating:4, text:'Ranbir Kapoor delivers a powerhouse performance. Dark, intense, and gripping from start to finish.', date:'Mar 6, 2024' },
  { name:'Rahul Verma', movie:'Jawan', rating:5, text:'Shah Rukh Khan\'s dual role is mind-blowing. Atlee\'s direction keeps you at the edge of your seat throughout.', date:'Mar 3, 2024' },
  { name:'Sneha Patel', movie:'Dunki', rating:4, text:'A heartwarming story about hope and friendship. Rajkumar Hirani\'s storytelling at its finest.', date:'Feb 28, 2024' },
];

function loadReviews() {
  const stored = localStorage.getItem(REVIEWS_KEY);
  return stored ? JSON.parse(stored) : defaultReviews;
}
function saveReviews(reviews) {
  localStorage.setItem(REVIEWS_KEY, JSON.stringify(reviews));
}
function getInitials(name) {
  return name.split(' ').map(n => n[0]).join('').toUpperCase().slice(0,2);
}
function renderStars(n) {
  return '★'.repeat(n) + '☆'.repeat(5 - n);
}
function timeAgo(dateStr) { return dateStr; }

function renderReviews(filter = 'All') {
  const container = document.getElementById('reviewsContainer');
  if (!container) return;
  const reviews = loadReviews();
  const filtered = filter === 'All' ? reviews : reviews.filter(r => r.movie === filter);
  if (filtered.length === 0) {
    container.innerHTML = `<div class="text-center py-4" style="color:var(--muted)">No reviews yet for this movie.</div>`;
    return;
  }
  container.innerHTML = filtered.map(r => `
    <div class="review-card reveal">
      <div class="review-header">
        <div class="review-avatar">${getInitials(r.name)}</div>
        <div>
          <div class="review-name">${r.name}</div>
          <div class="review-date">${r.date}</div>
        </div>
        <span class="review-movie-tag">${r.movie}</span>
      </div>
      <div class="review-stars">${renderStars(r.rating)}</div>
      <p class="review-text">${r.text}</p>
    </div>
  `).join('');
  container.querySelectorAll('.reveal').forEach(el => revealObs.observe(el));
}

function handleReviewSubmit(e) {
  e.preventDefault();
  const nameEl   = document.getElementById('reviewName');
  const movieEl  = document.getElementById('reviewMovie');
  const ratingEl = document.getElementById('reviewRating');
  const textEl   = document.getElementById('reviewText');
  const errEl    = document.getElementById('reviewError');
  if (!nameEl) return;

  // Validate
  if (!nameEl.value.trim() || !movieEl.value || !ratingEl.value || !textEl.value.trim()) {
    errEl.style.display = 'block';
    errEl.textContent = '⚠ Please fill in all fields before submitting.';
    return;
  }
  errEl.style.display = 'none';

  const review = {
    name:   nameEl.value.trim(),
    movie:  movieEl.value,
    rating: parseInt(ratingEl.value),
    text:   textEl.value.trim(),
    date:   new Date().toLocaleDateString('en-IN', {day:'numeric', month:'short', year:'numeric'}),
  };
  const reviews = loadReviews();
  reviews.unshift(review);
  saveReviews(reviews);
  e.target.reset();
  renderReviews();

  // Success toast
  const toast = document.getElementById('reviewToast');
  if (toast) {
    toast.style.display = 'block';
    setTimeout(() => { toast.style.display = 'none'; }, 3500);
  }
}

document.addEventListener('DOMContentLoaded', () => {
  renderReviews();
  const form = document.getElementById('reviewForm');
  if (form) form.addEventListener('submit', handleReviewSubmit);
  // Filter buttons
  document.querySelectorAll('.review-filter-btn').forEach(btn => {
    btn.addEventListener('click', function() {
      document.querySelectorAll('.review-filter-btn').forEach(b => b.classList.remove('active'));
      this.classList.add('active');
      renderReviews(this.dataset.movie);
    });
  });
});

/* ══ BOOKING MODULE ══════════════════════ */
function generateTicketId() {
  return 'CP' + Date.now().toString(36).toUpperCase().slice(-6);
}

function handleBooking(e) {
  e.preventDefault();
  const movieEl  = document.getElementById('bookMovie');
  const dateEl   = document.getElementById('bookDate');
  const showEl   = document.getElementById('bookShow');
  const seatsEl  = document.getElementById('bookSeats');
  const nameEl   = document.getElementById('bookName');
  const emailEl  = document.getElementById('bookEmail');
  const errEl    = document.getElementById('bookingError');
  const confirmEl = document.getElementById('bookingConfirm');
  if (!movieEl) return;

  // Clear
  errEl.style.display = 'none';

  // Validate
  if (!movieEl.value || !dateEl.value || !showEl.value || !seatsEl.value || !nameEl.value.trim() || !emailEl.value.trim()) {
    errEl.style.display = 'block';
    errEl.textContent = '⚠ Please fill in all booking details.';
    return;
  }
  if (!emailEl.value.includes('@') || !emailEl.value.includes('.')) {
    errEl.style.display = 'block';
    errEl.textContent = '⚠ Please enter a valid email address.';
    return;
  }
  const selectedDate = new Date(dateEl.value);
  const today = new Date(); today.setHours(0,0,0,0);
  if (selectedDate < today) {
    errEl.style.display = 'block';
    errEl.textContent = '⚠ Please select a future date.';
    return;
  }

  const ticketId = generateTicketId();
  document.getElementById('confirmMovie').textContent  = movieEl.options[movieEl.selectedIndex].text;
  document.getElementById('confirmDate').textContent   = new Date(dateEl.value).toLocaleDateString('en-IN',{weekday:'long',day:'numeric',month:'long',year:'numeric'});
  document.getElementById('confirmShow').textContent   = showEl.options[showEl.selectedIndex].text;
  document.getElementById('confirmSeats').textContent  = seatsEl.value;
  document.getElementById('confirmName').textContent   = nameEl.value.trim();
  document.getElementById('confirmTicket').textContent = ticketId;

  confirmEl.style.display = 'block';
  confirmEl.scrollIntoView({ behavior:'smooth', block:'center' });

  // Reset
  e.target.reset();
  document.querySelectorAll('.seat.selected').forEach(s => s.classList.remove('selected'));
}

document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('bookingForm');
  if (form) form.addEventListener('submit', handleBooking);

  // Seat map interaction
  document.querySelectorAll('.seat:not(.booked)').forEach(seat => {
    seat.addEventListener('click', function() {
      this.classList.toggle('selected');
      const count = document.querySelectorAll('.seat.selected').length;
      const seatsInput = document.getElementById('bookSeats');
      if (seatsInput) seatsInput.value = count || '';
    });
  });

  // Set min date to today
  const dateInput = document.getElementById('bookDate');
  if (dateInput) {
    const today = new Date().toISOString().split('T')[0];
    dateInput.min = today;
  }
});

/* ══ LOGIN MODULE ════════════════════════ */
function handleLogin(e) {
  e.preventDefault();
  const email    = document.getElementById('loginEmail')?.value.trim();
  const password = document.getElementById('loginPassword')?.value;
  const errEl    = document.getElementById('loginError');
  if (!errEl) return;

  if (!email || !password) {
    errEl.style.display = 'block'; errEl.textContent = '⚠ Please enter your email and password.'; return;
  }
  if (!email.includes('@')) {
    errEl.style.display = 'block'; errEl.textContent = '⚠ Please enter a valid email address.'; return;
  }
  if (password.length < 6) {
    errEl.style.display = 'block'; errEl.textContent = '⚠ Password must be at least 6 characters.'; return;
  }
  errEl.style.display = 'none';
  // Simulate login success
  document.getElementById('loginSuccess').style.display = 'block';
}

function handleRegister(e) {
  e.preventDefault();
  const name     = document.getElementById('regName')?.value.trim();
  const email    = document.getElementById('regEmail')?.value.trim();
  const password = document.getElementById('regPassword')?.value;
  const errEl    = document.getElementById('regError');
  if (!errEl) return;

  if (!name || !email || !password) {
    errEl.style.display = 'block'; errEl.textContent = '⚠ Please fill all fields.'; return;
  }
  if (!email.includes('@')) {
    errEl.style.display = 'block'; errEl.textContent = '⚠ Invalid email address.'; return;
  }
  if (password.length < 6) {
    errEl.style.display = 'block'; errEl.textContent = '⚠ Password must be at least 6 characters.'; return;
  }
  errEl.style.display = 'none';
  document.getElementById('regSuccess').style.display = 'block';
}

document.addEventListener('DOMContentLoaded', () => {
  const loginForm = document.getElementById('loginForm');
  if (loginForm) loginForm.addEventListener('submit', handleLogin);
  const regForm = document.getElementById('registerForm');
  if (regForm) regForm.addEventListener('submit', handleRegister);
});

/* ══ MOVIE FILTER ════════════════════════ */
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('.genre-filter-btn').forEach(btn => {
    btn.addEventListener('click', function() {
      document.querySelectorAll('.genre-filter-btn').forEach(b => b.classList.remove('active'));
      this.classList.add('active');
      const genre = this.dataset.genre;
      document.querySelectorAll('.movie-item').forEach(card => {
        const cardGenre = card.dataset.genre;
        card.style.display = (genre === 'All' || cardGenre === genre) ? '' : 'none';
      });
    });
  });
});

/* ══ SMOOTH SCROLL ═══════════════════════ */
document.addEventListener('click', e => {
  const anchor = e.target.closest('a[href^="#"]');
  if (!anchor) return;
  e.preventDefault();
  const target = document.querySelector(anchor.getAttribute('href'));
  if (target) target.scrollIntoView({ behavior:'smooth', block:'start' });
});
