/**
 * SMART CAR SERVICE CENTER - MULTI-PAGE PORTAL SCRIPT
 * Communicates with Java WebServer REST APIs and MySQL backend.
 * Provides fallback in-memory state when browsing directly via file://.
 */

const API_BASE = window.location.protocol.startsWith('http') ? '' : 'http://localhost:8080';

// In-Memory Seed State (For offline / file:// protocol fallback)
const LOCAL_STORE = {
  customers: [
    { customerId: "CUST101", name: "Aarav Mehta", phone: "9876543210", email: "aarav@example.com" },
    { customerId: "CUST102", name: "Diya Sharma", phone: "9812345678", email: "diya@example.com" },
    { customerId: "CUST103", name: "Rohan Gupta", phone: "9900112233", email: "rohan@example.com" },
    { customerId: "CUST104", name: "Sneha Nair", phone: "9845098450", email: "sneha@example.com" },
    { customerId: "CUST105", name: "Karthik Iyer", phone: "9741234567", email: "karthik@example.com" }
  ],
  vehicles: [
    { registrationNumber: "KA01AB1234", customerId: "CUST101", brand: "Toyota", model: "Innova Crysta", year: 2020, fuelType: "Diesel", mileage: 55000, historyCount: 2 },
    { registrationNumber: "KA05CD5678", customerId: "CUST102", brand: "Honda", model: "City", year: 2021, fuelType: "Petrol", mileage: 32000, historyCount: 1 },
    { registrationNumber: "KA03EF9012", customerId: "CUST103", brand: "Hyundai", model: "Creta", year: 2022, fuelType: "Diesel", mileage: 22000, historyCount: 0 },
    { registrationNumber: "KA04IJ7890", customerId: "CUST104", brand: "Maruti", model: "Swift", year: 2019, fuelType: "Petrol", mileage: 48000, historyCount: 0 },
    { registrationNumber: "KA08GH3456", customerId: "CUST105", brand: "Tata", model: "Nexon EV", year: 2023, fuelType: "EV", mileage: 12000, historyCount: 0 },
    { registrationNumber: "KA10KL1122", customerId: "CUST101", brand: "Mahindra", model: "XUV700", year: 2022, fuelType: "Diesel", mileage: 18000, historyCount: 1 }
  ],
  requests: [
    { serviceId: "SR101", vehicleNumber: "KA01AB1234", serviceType: "Emergency Engine Repair", priority: "EMERGENCY", priorityRank: 1, estimatedCost: 8500, status: "WAITING", assignedMechanic: "Unassigned" },
    { serviceId: "SR102", vehicleNumber: "KA05CD5678", serviceType: "Brake Pad Replacement", priority: "HIGH", priorityRank: 2, estimatedCost: 3800, status: "WAITING", assignedMechanic: "Unassigned" },
    { serviceId: "SR103", vehicleNumber: "KA03EF9012", serviceType: "Routine Oil Change", priority: "NORMAL", priorityRank: 4, estimatedCost: 2000, status: "WAITING", assignedMechanic: "Unassigned" },
    { serviceId: "SR104", vehicleNumber: "KA04IJ7890", serviceType: "General Inspection", priority: "NORMAL", priorityRank: 4, estimatedCost: 1500, status: "WAITING", assignedMechanic: "Unassigned" }
  ],
  mechanics: [
    { mechanicId: "M01", name: "Rajesh Kumar", specialization: "Engine", available: true, currentWorkload: 0 },
    { mechanicId: "M02", name: "Sunil Verma", specialization: "Brake", available: true, currentWorkload: 0 },
    { mechanicId: "M03", name: "Anil Sharma", specialization: "General", available: true, currentWorkload: 0 },
    { mechanicId: "M04", name: "Vikram Patel", specialization: "Electrical", available: true, currentWorkload: 0 },
    { mechanicId: "M05", name: "Dinesh Rao", specialization: "AC & Climate", available: true, currentWorkload: 0 }
  ],
  bills: [
    { invoiceId: "INV501", vehicleNumber: "KA01AB1234", serviceId: "SR095", serviceType: "Brake Overhaul", serviceCharge: 4800, partsCost: 1200, labourCost: 800, discount: 200, tax: 1188, totalAmount: 7788 }
  ],
  stack: [
    { serviceId: "SR095", date: "2026-05-10", serviceType: "Brake Overhaul", mechanicName: "Sunil Verma", cost: 7788, status: "COMPLETED" },
    { serviceId: "SR092", date: "2026-03-20", serviceType: "AC Servicing", mechanicName: "Dinesh Rao", cost: 3500, status: "COMPLETED" }
  ]
};

// Global Toast
function showToast(message, isSuccess = true) {
  let toast = document.getElementById('globalToast');
  if (!toast) {
    toast = document.createElement('div');
    toast.id = 'globalToast';
    toast.className = 'toast-msg';
    document.body.appendChild(toast);
  }
  toast.innerText = (isSuccess ? '✓ ' : '✕ ') + message;
  toast.style.borderColor = isSuccess ? 'var(--primary)' : 'var(--emergency)';
  toast.style.display = 'block';
  setTimeout(() => { toast.style.display = 'none'; }, 3200);
}

// Check Database Connection Status
async function checkDbStatus() {
  try {
    const res = await fetch(`${API_BASE}/api/db/status`);
    if (res.ok) {
      const data = await res.json();
      const pill = document.getElementById('dbStatusIndicator');
      if (pill) {
        if (data.connected) {
          pill.innerHTML = '<span class="db-dot"></span> MySQL Connected';
          pill.style.color = 'var(--mint-text)';
        } else {
          pill.innerHTML = '<span class="db-dot" style="background:var(--amber-orange)"></span> In-Memory Mode';
          pill.style.color = 'var(--amber-text)';
        }
      }
    }
  } catch (e) {
    const pill = document.getElementById('dbStatusIndicator');
    if (pill) {
      pill.innerHTML = '<span class="db-dot" style="background:var(--amber-orange)"></span> In-Memory Mode';
      pill.style.color = 'var(--amber-text)';
    }
  }
}

// Simple Session Auth Guard & Logout Control
function initAuthSession() {
  const isLoginPage = window.location.pathname.toLowerCase().endsWith('login.html');
  const rawUser = sessionStorage.getItem('apexUser');

  if (!rawUser && !isLoginPage) {
    window.location.href = 'login.html';
    return;
  }

  if (rawUser && !isLoginPage) {
    try {
      const user = JSON.parse(rawUser);
      const navActions = document.querySelector('.nav-actions-group');
      if (navActions && !document.getElementById('logoutBtn')) {
        const logoutBtn = document.createElement('button');
        logoutBtn.id = 'logoutBtn';
        logoutBtn.type = 'button';
        logoutBtn.className = 'btn btn-outline';
        logoutBtn.style.padding = '7px 14px';
        logoutBtn.style.fontSize = '0.82rem';
        logoutBtn.title = `Signed in as ${user.displayName || user.username} (${user.role || 'Staff'})`;
        logoutBtn.textContent = `Sign Out (${user.displayName || user.username})`;
        logoutBtn.addEventListener('click', () => {
          sessionStorage.removeItem('apexUser');
          window.location.href = 'login.html';
        });
        navActions.appendChild(logoutBtn);
      }
    } catch (e) {
      sessionStorage.removeItem('apexUser');
      window.location.href = 'login.html';
    }
  }
}

initAuthSession();

document.addEventListener('DOMContentLoaded', () => {
  initAuthSession();
  checkDbStatus();
});
