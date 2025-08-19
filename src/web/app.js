// Digital Library App - ES6 Advanced Frontend
class LibraryApp {
  constructor() {
    this.apiBase = '/api';
    this.books = [];
    this.users = [];
    this.activeTab = 'dashboard';
    this.activityLog = ['Sistema avviato'];
    this.init();
  }

  async init() {
    this.showLoading();
    await this.loadData();
    this.setupEventListeners();
    this.updateStats();
    this.hideLoading();
    this.showToast('Sistema caricato con successo!', 'success');
  }

  // API Methods
  async fetchJson(url, options = {}) {
    try {
      const response = await fetch(url, {
        headers: { 'Content-Type': 'application/json' },
        ...options
      });
      return await response.json();
    } catch (error) {
      this.showToast('Errore di connessione', 'error');
      throw error;
    }
  }

  async loadData() {
    try {
      [this.books, this.users] = await Promise.all([
        this.fetchJson(`${this.apiBase}/books`),
        this.fetchJson(`${this.apiBase}/users`)
      ]);
    } catch (error) {
      console.error('Error loading data:', error);
    }
  }

  // UI Setup
  setupEventListeners() {
    // Navigation
    document.querySelectorAll('.nav-btn').forEach(btn => {
      btn.addEventListener('click', async (e) => {
        await this.switchTab(e.target.dataset.tab);
      });
    });

    // Quick actions
    document.getElementById('quickAddBook').addEventListener('click', () => this.showModal('modalAddBook'));
    document.getElementById('quickAddUser').addEventListener('click', () => this.showModal('modalAddUser'));
    document.getElementById('quickLoan').addEventListener('click', async () => await this.switchTab('loans'));

    // Add buttons
    document.getElementById('showAddBook').addEventListener('click', () => this.showModal('modalAddBook'));
    document.getElementById('showAddUser').addEventListener('click', () => this.showModal('modalAddUser'));

    // Modal controls
    document.querySelectorAll('.modal-close, .modal-cancel').forEach(btn => {
      btn.addEventListener('click', (e) => {
        const modal = e.target.closest('.modal');
        this.hideModal(modal.id);
      });
    });

    // Forms
    document.getElementById('addBookForm').addEventListener('submit', (e) => this.handleAddBook(e));
    document.getElementById('addUserForm').addEventListener('submit', (e) => this.handleAddUser(e));

    // Search
    document.getElementById('searchBooks').addEventListener('input', (e) => this.filterBooks(e.target.value));
    document.getElementById('searchUsers').addEventListener('input', (e) => this.filterUsers(e.target.value));

    // Loan management
    document.getElementById('btnBorrow').addEventListener('click', () => this.handleBorrow());
    document.getElementById('btnReturn').addEventListener('click', () => this.handleReturn());

    // Click outside modal to close
    document.querySelectorAll('.modal').forEach(modal => {
      modal.addEventListener('click', (e) => {
        if (e.target === modal) this.hideModal(modal.id);
      });
    });
  }

  // Tab Management
  async switchTab(tabName) {
    // Update nav buttons
    document.querySelectorAll('.nav-btn').forEach(btn => {
      btn.classList.toggle('active', btn.dataset.tab === tabName);
    });

    // Update content
    document.querySelectorAll('.tab-content').forEach(content => {
      content.classList.toggle('active', content.id === tabName);
    });

    this.activeTab = tabName;

    // Load tab-specific content
    switch (tabName) {
      case 'books':
        this.renderBooks();
        break;
      case 'users':
        await this.renderUsersWithLoans();
        break;
      case 'loans':
        this.renderLoans();
        break;
      case 'dashboard':
        this.renderDashboard();
        break;
    }
  }

  // Rendering Methods
  renderBooks(filter = '') {
    const container = document.getElementById('booksGrid');
    const filteredBooks = this.books.filter(book => 
      book.titolo.toLowerCase().includes(filter.toLowerCase()) ||
      book.autore.toLowerCase().includes(filter.toLowerCase())
    );

    container.innerHTML = filteredBooks.map(book => `
      <div class="book-card" data-isbn="${book.isbn}">
        <div class="book-header">
          <h4>${book.titolo}</h4>
          <span class="book-status ${book.disponibile ? 'available' : 'borrowed'}">
            <i class="fas ${book.disponibile ? 'fa-check-circle' : 'fa-clock'}"></i>
            ${book.disponibile ? 'Disponibile' : 'In prestito'}
          </span>
        </div>
        <p class="book-author"><i class="fas fa-user"></i> ${book.autore}</p>
        <p class="book-year"><i class="fas fa-calendar"></i> ${book.annoPublicazione || 'N/D'}</p>
        <p class="book-isbn"><i class="fas fa-barcode"></i> ${book.isbn || 'N/D'}</p>
        <div class="book-actions">
          ${book.disponibile ? 
            `<button class="btn-success btn-sm" onclick="app.quickBorrow('${book.isbn}')">
              <i class="fas fa-handshake"></i> Presta
            </button>` :
            `<button class="btn-warning btn-sm" onclick="app.quickReturn('${book.isbn}')">
              <i class="fas fa-undo"></i> Restituisci
            </button>`
          }
        </div>
      </div>
    `).join('');

    this.animateCards('.book-card');
  }

  // Refresh current view after data changes
  async refreshCurrentView() {
    switch (this.activeTab) {
      case 'books':
        this.renderBooks();
        break;
      case 'users':
        await this.renderUsersWithLoans();
        break;
      case 'loans':
        this.renderLoans();
        break;
      case 'dashboard':
        this.renderDashboard();
        break;
    }
  }

  // Enhanced user rendering with real-time loan data
  async renderUsersWithLoans(filter = '') {
    const container = document.getElementById('usersGrid');
    const filteredUsers = this.users.filter(user => 
      user.nome.toLowerCase().includes(filter.toLowerCase()) ||
      user.email.toLowerCase().includes(filter.toLowerCase())
    );

    // Get loan counts for each user
    const usersWithLoanData = await Promise.all(
      filteredUsers.map(async (user) => {
        try {
          const loans = await this.fetchJson(`${this.apiBase}/users/${encodeURIComponent(user.email)}/loans`);
          return { ...user, currentLoans: loans.length, loanDetails: loans };
        } catch (error) {
          console.error(`Error fetching loans for ${user.email}:`, error);
          return { ...user, currentLoans: 0, loanDetails: [] };
        }
      })
    );

    container.innerHTML = usersWithLoanData.map(user => `
      <div class="user-card" data-email="${user.email}">
        <div class="user-header">
          <h4>${user.nome}</h4>
          <span class="user-status ${user.attivo ? 'active' : 'inactive'}">
            <i class="fas ${user.attivo ? 'fa-check-circle' : 'fa-times-circle'}"></i>
            ${user.attivo ? 'Attivo' : 'Inattivo'}
          </span>
        </div>
        <p class="user-email"><i class="fas fa-envelope"></i> ${user.email}</p>
        <p class="user-age"><i class="fas fa-birthday-cake"></i> ${user.eta || 'N/D'} anni</p>
        <p class="user-loans ${user.currentLoans > 0 ? 'has-loans' : ''}">
          <i class="fas fa-books"></i> 
          ${user.currentLoans} libri in prestito
          ${user.currentLoans > 0 ? `<span class="loan-indicator">●</span>` : ''}
        </p>
        ${user.currentLoans > 0 ? `
          <div class="user-loan-list">
            ${user.loanDetails.map(book => `
              <div class="loan-item">
                <span>${book.titolo}</span>
                <button class="btn-warning btn-xs" onclick="app.returnBook('${user.email}', '${book.isbn}')">
                  <i class="fas fa-undo"></i>
                </button>
              </div>
            `).join('')}
          </div>
        ` : ''}
        <div class="user-actions">
          <button class="btn-primary btn-sm" onclick="app.viewUserLoans('${user.email}')">
            <i class="fas fa-eye"></i> Dettagli
          </button>
          ${user.currentLoans === 0 ? `
            <button class="btn-success btn-sm" onclick="app.quickLoanToUser('${user.email}')">
              <i class="fas fa-plus"></i> Presta
            </button>
          ` : ''}
        </div>
      </div>
    `).join('');

    this.animateCards('.user-card');
  }

  renderLoans() {
    this.populateSelects();
    this.renderActiveLoans();
  }

  populateSelects() {
    // Populate user selects
    const userSelects = ['loanUser', 'returnUser'];
    userSelects.forEach(selectId => {
      const select = document.getElementById(selectId);
      select.innerHTML = '<option value="">Seleziona utente...</option>' +
        this.users.map(user => 
          `<option value="${user.email}">${user.nome} (${user.email})</option>`
        ).join('');
    });

    // Populate book selects
    const bookSelects = ['loanBook', 'returnBook'];
    bookSelects.forEach(selectId => {
      const select = document.getElementById(selectId);
      if (selectId === 'loanBook') {
        // Only available books for borrowing
        const availableBooks = this.books.filter(book => book.disponibile);
        select.innerHTML = '<option value="">Seleziona libro...</option>' +
          availableBooks.map(book => 
            `<option value="${book.isbn}">${book.titolo} (${book.isbn})</option>`
          ).join('');
      } else {
        // All books for returning
        select.innerHTML = '<option value="">Seleziona libro...</option>' +
          this.books.map(book => 
            `<option value="${book.isbn}">${book.titolo} (${book.isbn})</option>`
          ).join('');
      }
    });
  }

  async renderActiveLoans() {
    const container = document.getElementById('activeLoans');
    container.innerHTML = '<h3><i class="fas fa-list"></i> Prestiti Attivi</h3>';
    
    const activeLoansContainer = document.createElement('div');
    activeLoansContainer.className = 'loans-list';
    
    for (const user of this.users.filter(u => u.numeroLibriInPrestito > 0)) {
      try {
        const loans = await this.fetchJson(`${this.apiBase}/users/${encodeURIComponent(user.email)}/loans`);
        if (loans.length > 0) {
          const loanCard = document.createElement('div');
          loanCard.className = 'card loan-card';
          loanCard.innerHTML = `
            <h4>${user.nome} (${user.email})</h4>
            <div class="loan-books">
              ${loans.map(book => `
                <div class="loan-book">
                  <span>${book.titolo}</span>
                  <button class="btn-warning btn-sm" onclick="app.returnBook('${user.email}', '${book.isbn}')">
                    <i class="fas fa-undo"></i> Restituisci
                  </button>
                </div>
              `).join('')}
            </div>
          `;
          activeLoansContainer.appendChild(loanCard);
        }
      } catch (error) {
        console.error('Error fetching user loans:', error);
      }
    }
    
    container.appendChild(activeLoansContainer);
  }

  renderDashboard() {
    this.updateRecentActivity();
    this.updatePopularBooks();
  }

  updateRecentActivity() {
    const container = document.getElementById('recentActivity');
    const activities = this.activityLog.slice(-5).reverse();
    
    container.innerHTML = activities.map((activity, index) => `
      <div class="activity-item" style="animation-delay: ${index * 0.1}s">
        <i class="fas fa-info-circle"></i>
        <span>${activity}</span>
        <small>ora</small>
      </div>
    `).join('');
  }

  updatePopularBooks() {
    const container = document.getElementById('popularBooks');
    const popularBooks = this.books.slice(0, 3);
    
    container.innerHTML = popularBooks.map((book, index) => `
      <div class="book-mini" style="animation-delay: ${index * 0.1}s">
        <strong>${book.titolo}</strong><br>
        <small>${book.autore}</small>
      </div>
    `).join('');
  }

  // Form Handlers
  async handleAddBook(e) {
    e.preventDefault();
    this.showLoading();

    const bookData = {
      titolo: document.getElementById('bookTitle').value,
      autore: document.getElementById('bookAuthor').value,
      isbn: document.getElementById('bookIsbn').value,
      annoPublicazione: parseInt(document.getElementById('bookYear').value) || 0
    };

    try {
      const newBook = await this.fetchJson(`${this.apiBase}/books`, {
        method: 'POST',
        body: JSON.stringify(bookData)
      });

      this.books.push(newBook);
      this.hideModal('modalAddBook');
      this.updateStats();
      this.renderBooks();
      this.addActivity(`Aggiunto libro: ${newBook.titolo}`);
      this.showToast('Libro aggiunto con successo!', 'success');
      e.target.reset();
    } catch (error) {
      this.showToast('Errore durante l\'aggiunta del libro', 'error');
    } finally {
      this.hideLoading();
    }
  }

  async handleAddUser(e) {
    e.preventDefault();
    this.showLoading();

    const userData = {
      nome: document.getElementById('userName').value,
      email: document.getElementById('userEmail').value,
      eta: parseInt(document.getElementById('userAge').value) || 0
    };

    try {
      const newUser = await this.fetchJson(`${this.apiBase}/users`, {
        method: 'POST',
        body: JSON.stringify(userData)
      });

      this.users.push(newUser);
      this.hideModal('modalAddUser');
      this.updateStats();
      this.renderUsers();
      this.addActivity(`Aggiunto utente: ${newUser.nome}`);
      this.showToast('Utente aggiunto con successo!', 'success');
      e.target.reset();
    } catch (error) {
      this.showToast('Errore durante l\'aggiunta dell\'utente', 'error');
    } finally {
      this.hideLoading();
    }
  }

  // Loan Management
  async handleBorrow() {
    const email = document.getElementById('loanUser').value;
    const isbn = document.getElementById('loanBook').value;

    if (!email || !isbn) {
      this.showToast('Seleziona utente e libro', 'warning');
      return;
    }

    await this.borrowBook(email, isbn);
  }

  async handleReturn() {
    const email = document.getElementById('returnUser').value;
    const isbn = document.getElementById('returnBook').value;

    if (!email || !isbn) {
      this.showToast('Seleziona utente e libro', 'warning');
      return;
    }

    await this.returnBook(email, isbn);
  }

  async borrowBook(email, isbn) {
    this.showLoading();
    try {
      await this.fetchJson(`${this.apiBase}/borrow`, {
        method: 'POST',
        body: JSON.stringify({ email, isbn })
      });

      // Aggiorna i dati e sincronizza lo stato
      await this.loadData();
      await this.refreshCurrentView();
      this.updateStats();
      
      const user = this.users.find(u => u.email === email);
      const book = this.books.find(b => b.isbn === isbn);
      this.addActivity(`Prestito: ${book?.titolo} a ${user?.nome}`);
      this.showToast('Prestito registrato con successo!', 'success');
    } catch (error) {
      this.showToast('Errore durante il prestito', 'error');
    } finally {
      this.hideLoading();
    }
  }

  async returnBook(email, isbn) {
    this.showLoading();
    try {
      await this.fetchJson(`${this.apiBase}/return`, {
        method: 'POST',
        body: JSON.stringify({ email, isbn })
      });

      // Aggiorna i dati e sincronizza lo stato
      await this.loadData();
      await this.refreshCurrentView();
      this.updateStats();
      
      const user = this.users.find(u => u.email === email);
      const book = this.books.find(b => b.isbn === isbn);
      this.addActivity(`Restituzione: ${book?.titolo} da ${user?.nome}`);
      this.showToast('Restituzione registrata con successo!', 'success');
    } catch (error) {
      this.showToast('Errore durante la restituzione', 'error');
    } finally {
      this.hideLoading();
    }
  }

  // Quick actions
  async quickBorrow(isbn) {
    // Find available users and show quick selection
    const availableUsers = this.users.filter(u => u.attivo);
    if (availableUsers.length === 0) {
      this.showToast('Nessun utente disponibile', 'warning');
      return;
    }

    const userEmail = prompt(`Seleziona utente per il prestito:\n${availableUsers.map((u, i) => `${i + 1}. ${u.nome} (${u.email})`).join('\n')}\n\nInserisci l'email:`);
    
    if (userEmail && availableUsers.some(u => u.email === userEmail)) {
      await this.borrowBook(userEmail, isbn);
    }
  }

  async quickReturn(isbn) {
    // Find users who have this book
    for (const user of this.users) {
      try {
        const loans = await this.fetchJson(`${this.apiBase}/users/${encodeURIComponent(user.email)}/loans`);
        if (loans.some(book => book.isbn === isbn)) {
          await this.returnBook(user.email, isbn);
          return;
        }
      } catch (error) {
        console.error('Error checking user loans:', error);
      }
    }
    this.showToast('Impossibile trovare chi ha in prestito questo libro', 'error');
  }

  async viewUserLoans(email) {
    try {
      this.showLoading(true);
      const loans = await this.fetchJson(`${this.apiBase}/users/${encodeURIComponent(email)}/loans`);
      const user = this.users.find(u => u.email === email);
      
      const modal = document.getElementById('actionModal');
      const content = document.getElementById('modalContent');
      
      content.innerHTML = `
        <div class="user-loans-modal">
          <h3><i class="fas fa-user-graduate"></i> Prestiti di ${user?.nome || email}</h3>
          ${loans.length === 0 ? `
            <div class="no-loans">
              <i class="fas fa-book-open fa-3x"></i>
              <p>Nessun libro in prestito</p>
            </div>
          ` : `
            <div class="loans-list">
              ${loans.map(book => `
                <div class="loan-detail">
                  <div class="loan-book-info">
                    <h4>${book.titolo}</h4>
                    <p><strong>Autore:</strong> ${book.autore}</p>
                    <p><strong>ISBN:</strong> ${book.isbn}</p>
                    <p><strong>Genere:</strong> ${book.genere}</p>
                  </div>
                  <button class="btn-warning" onclick="app.returnBookFromModal('${email}', '${book.isbn}')">
                    <i class="fas fa-undo"></i> Restituisci
                  </button>
                </div>
              `).join('')}
            </div>
          `}
        </div>
      `;
      
      modal.style.display = 'flex';
    } catch (error) {
      this.showToast('Errore nel caricamento dei prestiti', 'error');
    } finally {
      this.showLoading(false);
    }
  }

  // Quick loan functionality
  async quickLoanToUser(userEmail) {
    const availableBooks = this.books.filter(book => book.disponibile);
    if (availableBooks.length === 0) {
      this.showToast('Nessun libro disponibile per il prestito', 'warning');
      return;
    }

    const modal = document.getElementById('actionModal');
    const content = document.getElementById('modalContent');
    
    content.innerHTML = `
      <h3><i class="fas fa-hand-holding-heart"></i> Prestito Rapido</h3>
      <p>Seleziona un libro da prestare a <strong>${userEmail}</strong>:</p>
      <div class="book-selection">
        ${availableBooks.map(book => `
          <div class="book-option" onclick="app.executeLoan('${userEmail}', '${book.isbn}')">
            <div class="book-mini">
              <h5>${book.titolo}</h5>
              <p><strong>Autore:</strong> ${book.autore}</p>
              <p><strong>ISBN:</strong> ${book.isbn}</p>
            </div>
            <i class="fas fa-arrow-right"></i>
          </div>
        `).join('')}
      </div>
    `;
    
    modal.style.display = 'flex';
  }

  async executeLoan(userEmail, isbn) {
    try {
      this.closeModal();
      this.showLoading(true);
      
      const response = await fetch(`${this.apiBase}/borrow`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ userEmail, isbn })
      });

      if (response.ok) {
        this.showToast('Prestito effettuato con successo!', 'success');
        await this.loadData();
        await this.refreshCurrentView();
      } else {
        const error = await response.text();
        this.showToast(`Errore: ${error}`, 'error');
      }
    } catch (error) {
      this.showToast('Errore di connessione', 'error');
    } finally {
      this.showLoading(false);
    }
  }

  async returnBookFromModal(userEmail, isbn) {
    await this.returnBook(userEmail, isbn);
    this.closeModal();
  }

  // Filter methods
  filterBooks(query) {
    this.renderBooks(query);
  }

  async filterUsers(query) {
    await this.renderUsersWithLoans(query);
  }

  // UI Utilities
  showModal(modalId) {
    const modal = document.getElementById(modalId);
    modal.classList.add('active');
    document.body.style.overflow = 'hidden';
  }

  hideModal(modalId) {
    const modal = document.getElementById(modalId);
    modal.classList.remove('active');
    document.body.style.overflow = '';
  }

  showLoading() {
    document.getElementById('loadingOverlay').classList.add('active');
  }

  hideLoading() {
    document.getElementById('loadingOverlay').classList.remove('active');
  }

  showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `
      <div style="display: flex; align-items: center; gap: 0.5rem;">
        <i class="fas ${this.getToastIcon(type)}"></i>
        <span>${message}</span>
      </div>
    `;

    document.getElementById('toastContainer').appendChild(toast);

    setTimeout(() => {
      toast.style.animation = 'slideInRight 0.3s ease-out reverse';
      setTimeout(() => toast.remove(), 300);
    }, 3000);
  }

  getToastIcon(type) {
    const icons = {
      success: 'fa-check-circle',
      error: 'fa-exclamation-circle',
      warning: 'fa-exclamation-triangle',
      info: 'fa-info-circle'
    };
    return icons[type] || icons.info;
  }

  updateStats() {
    document.getElementById('totalBooks').textContent = this.books.length;
    document.getElementById('totalUsers').textContent = this.users.length;
    
    // Calculate total loans
    const totalLoans = this.users.reduce((sum, user) => sum + (user.numeroLibriInPrestito || 0), 0);
    document.getElementById('totalLoans').textContent = totalLoans;
  }

  addActivity(activity) {
    this.activityLog.push(activity);
    if (this.activityLog.length > 10) {
      this.activityLog.shift();
    }
    if (this.activeTab === 'dashboard') {
      this.updateRecentActivity();
    }
  }

  animateCards(selector) {
    const cards = document.querySelectorAll(selector);
    cards.forEach((card, index) => {
      card.style.opacity = '0';
      card.style.transform = 'translateY(20px)';
      card.style.animation = `fadeInUp 0.5s ease-out ${index * 0.1}s forwards`;
    });
  }
}

// CSS for additional animations
const additionalCSS = `
@keyframes fadeInUp {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.book-status, .user-status {
  padding: 0.25rem 0.5rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  gap: 0.25rem;
}

.book-status.available, .user-status.active {
  background: #dcfce7;
  color: #166534;
}

.book-status.borrowed, .user-status.inactive {
  background: #fef3c7;
  color: #92400e;
}

.book-header, .user-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.book-actions, .user-actions {
  margin-top: 1rem;
}

.btn-sm {
  padding: 0.5rem 0.75rem;
  font-size: 0.875rem;
}

.loans-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.loan-card h4 {
  margin-bottom: 1rem;
  color: var(--primary);
}

.loan-books {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.loan-book {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5rem;
  background: var(--light);
  border-radius: var(--border-radius);
}
`;

// Inject additional CSS
const style = document.createElement('style');
style.textContent = additionalCSS;
document.head.appendChild(style);

// Initialize the app
const app = new LibraryApp();

// Make app globally available for onclick handlers
window.app = app;