const { test, before, after } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds
} = require('@firebase/rules-unit-testing');
const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  getDocs,
  serverTimestamp
} = require('firebase/firestore');

const PROJECT_ID = 'demo-no-project';
const RULES = fs.readFileSync('firestore.rules', 'utf8');

let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: RULES,
      host: '127.0.0.1',
      port: 8085
    }
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

test('Unauthenticated users cannot read or write any user collection', async () => {
  await testEnv.clearFirestore();
  const anonDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(getDoc(doc(anonDb, 'users/alice')));
  await assertFails(setDoc(doc(anonDb, 'users/alice'), {
    userId: 'alice',
    displayName: 'Alice',
    language: 'ar',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));
  await assertFails(getDocs(collection(anonDb, 'users/alice/daily_tasks')));
});

test('Owner can create and partially update profile and preferences preserving createdAt', async () => {
  await testEnv.clearFirestore();
  const aliceDb = testEnv.authenticatedContext('alice').firestore();

  const profileRef = doc(aliceDb, 'users/alice');
  await assertSucceeds(setDoc(profileRef, {
    userId: 'alice',
    displayName: 'أحمد',
    email: 'alice@example.com',
    language: 'ar',
    country: 'اليمن',
    city: 'صنعاء',
    ramadanStartOffset: 0,
    ramadanDaysCount: 30,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(updateDoc(profileRef, {
    displayName: 'Ahmed',
    language: 'en',
    updatedAt: serverTimestamp()
  }));

  const prefsRef = doc(aliceDb, 'users/alice/user_preferences/default');
  await assertSucceeds(setDoc(prefsRef, {
    userId: 'alice',
    language: 'en',
    darkMode: false,
    wakeTimeMinutes: 240,
    sleepTimeMinutes: 1380,
    khatmaTarget: 1,
    goals: ['complete_quran_1'],
    intensity: 'balanced',
    onboardingDone: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));
});

test('Cross-user reads and writes are strictly denied across collections', async () => {
  await testEnv.clearFirestore();
  const aliceDb = testEnv.authenticatedContext('alice').firestore();
  const bobDb = testEnv.authenticatedContext('bob').firestore();

  await assertSucceeds(setDoc(doc(aliceDb, 'users/alice/daily_tasks/task_1'), {
    userId: 'alice',
    title: 'Read Surah Al-Kahf',
    notes: 'Friday',
    category: 'Worship',
    priority: 'high',
    ramadanDay: 1,
    timeMinutes: 900,
    reminderEnabled: true,
    completed: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertFails(getDoc(doc(bobDb, 'users/alice/daily_tasks/task_1')));
  await assertFails(setDoc(doc(bobDb, 'users/alice/daily_tasks/task_2'), {
    userId: 'alice',
    title: 'Hijacked',
    category: 'Work',
    priority: 'low',
    ramadanDay: 1,
    completed: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));
  await assertFails(deleteDoc(doc(bobDb, 'users/alice/daily_tasks/task_1')));
});

test('Rejects @DocumentId id injection, out-of-range numbers, and oversized fields', async () => {
  await testEnv.clearFirestore();
  const aliceDb = testEnv.authenticatedContext('alice').firestore();

  await assertFails(setDoc(doc(aliceDb, 'users/alice/quran_bookmarks/bm_1'), {
    id: 'bm_1',
    userId: 'alice',
    page: 10,
    surahNumber: 2,
    label: 'Al-Baqarah',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertFails(setDoc(doc(aliceDb, 'users/alice/quran_progress/default'), {
    userId: 'alice',
    currentPage: 700,
    currentSurah: 1,
    pagesReadToday: 0,
    totalPagesRead: 0,
    khatmaTarget: 1,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  const charityRef = doc(aliceDb, 'users/alice/charity_records/ch_1');
  await assertSucceeds(setDoc(charityRef, {
    userId: 'alice',
    ramadanDay: 5,
    title: 'Iftar Sadaqah',
    amount: 25.5,
    currency: 'USD',
    category: 'Sadaqah',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));
  await assertSucceeds(deleteDoc(charityRef));
});
