const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    language: "es",
    protagonistRole: "obsidian_girl",
    obsidianName: "Valeria",
    solarName: "Ximena",
    friendName: "Mateo",
    kokoroAvatarName: "Akira",
    pronouns: "ella/she",
    hairStyle: "LONG_FLOWING",
    hairColor: "OBSIDIAN_VIOLET",
    eyeColor: "AMBER",
    outfitStyle: "MYSTIC_SEAL",
    accessory: "OBSIDIAN_SHARDS",
    personality: "FIERCE",
    avatarInterests: ["Música indie", "Leyendas"],
    musicEnabled: true,
    musicVolumePct: 75,
    createdAt: now,
    updatedAt: now,
  };
}

function validNocheMuertosRun(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    gameMode: "noche_muertos",
    status: "active",
    language: "es",
    protagonistRole: "obsidian_girl",
    protagonistName: "Valeria",
    castNames: {
      obsidian_girl: "Valeria",
      solar_girl: "Ximena",
      best_friend: "Mateo",
    },
    pronouns: "ella/she",
    hairStyle: "LONG_FLOWING",
    hairColor: "OBSIDIAN_VIOLET",
    eyeColor: "AMBER",
    outfitStyle: "MYSTIC_SEAL",
    accessory: "OBSIDIAN_SHARDS",
    personality: "FIERCE",
    avatarInterests: ["Música indie", "Leyendas"],
    activeLoveInterests: ["solar_girl", "best_friend"],
    characterInterests: {
      obsidian_girl: ["Música indie", "Leyendas"],
      solar_girl: ["Arte floral", "Astronomía"],
      best_friend: ["Kendo", "Fotografía nocturna"],
    },
    characterTones: {
      obsidian_girl: "fierce",
      solar_girl: "warm",
      best_friend: "loyal",
    },
    affinities: {
      obsidian_girl: 0,
      solar_girl: 25,
      best_friend: 25,
    },
    currentTimeline: "preparatoria_cempasuchil",
    chapterNumber: 1,
    sceneCount: 1,
    currentSpeaker: "Mateo",
    currentSpeakerRole: "best_friend",
    currentEmotion: "warm",
    currentDialogue: "Las flores de cempasúchil empezaron a brillar en el patio.",
    currentNarration: "El aire de otoño anuncia el despertar del sello.",
    choiceLabels: ["Tomar la mano de Ximena", "Seguir a Mateo"],
    choiceTargets: ["solar_girl", "best_friend"],
    choiceAffinities: [10, 10],
    choiceTimelines: ["plaza_animas", "plaza_animas"],
    storyLog: ["Inicio en Preparatoria Cempasúchil"],
    createdAt: now,
    updatedAt: now,
  };
}

function validKokoroRun(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    gameMode: "kokoroverse",
    status: "active",
    language: "es",
    protagonistRole: "custom_avatar",
    protagonistName: "Akira",
    castNames: {
      haru: "Haru",
      ren: "Ren",
      sora: "Sora",
      mika: "Mika",
    },
    pronouns: "elle/they",
    hairStyle: "WAVY",
    hairColor: "SAKURA_PINK",
    eyeColor: "TEAL",
    outfitStyle: "SCHOOL_BLAZER",
    accessory: "STAR_PIN",
    personality: "DREAMER",
    avatarInterests: ["Música indie", "Astronomía"],
    activeLoveInterests: ["haru", "ren", "sora", "mika"],
    characterInterests: {
      haru: ["Guitarra acústica", "Composición"],
      ren: ["Bocetos urbanos", "Café negro"],
      sora: ["Astrofotografía", "Té verde"],
      mika: ["Synthwave", "Repostería"],
    },
    characterTones: {
      haru: "warm",
      ren: "mysterious",
      sora: "bright",
      mika: "playful",
    },
    affinities: {
      haru: 25,
      ren: 15,
      sora: 20,
      mika: 18,
    },
    currentTimeline: "sakura_academy",
    chapterNumber: 1,
    sceneCount: 1,
    currentSpeaker: "Haru",
    currentSpeakerRole: "haru",
    currentEmotion: "smile",
    currentDialogue: "Las flores de cerezo cayeron justo cuando llegaste.",
    currentNarration: "La azotea de Academia Sakura brilla bajo la tarde dorada.",
    choiceLabels: ["Hablar de música", "Saltar a Shibuya"],
    choiceTargets: ["haru", "ren"],
    choiceAffinities: [10, 8],
    choiceTimelines: ["sakura_academy", "rainy_shibuya"],
    storyLog: ["Inicio en Academia Sakura"],
    createdAt: now,
    updatedAt: now,
  };
}

function validEndingPayload(uid, runId, gameMode) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    runId: runId,
    gameMode: gameMode,
    title: gameMode === "noche_muertos" ? "Promesa de Cempasúchil" : "Ecos bajo el Cerezo",
    category: "true_romance",
    protagonistRole: gameMode === "noche_muertos" ? "obsidian_girl" : "custom_avatar",
    protagonistName: gameMode === "noche_muertos" ? "Valeria" : "Akira",
    partnerRole: gameMode === "noche_muertos" ? "best_friend" : "haru",
    partnerName: gameMode === "noche_muertos" ? "Mateo" : "Haru",
    timeline: gameMode === "noche_muertos" ? "plaza_animas" : "sakura_academy",
    summary: "Un romance inolvidable a través de las líneas temporales.",
    language: "es",
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write profile, runs, or endings", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("runs").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("endings").get());
});

test("Authenticated owner can create and update both Noche de Muertos and KokoroVerse runs", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));

  const run1 = alice.collection("users").doc(ALICE_UID).collection("runs").doc("run_muertos_1");
  await assertSucceeds(run1.set(validNocheMuertosRun(ALICE_UID)));
  await assertSucceeds(
    run1.update({
      currentTimeline: "plaza_animas",
      sceneCount: 2,
      affinities: { obsidian_girl: 0, solar_girl: 35, best_friend: 32 },
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    run1.update({
      status: "completed",
      endingId: "end_1",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(run1.update({ sceneCount: 3, updatedAt: new Date(Date.now() - 200) }));

  const run2 = alice.collection("users").doc(ALICE_UID).collection("runs").doc("run_kokoro_1");
  await assertSucceeds(run2.set(validKokoroRun(ALICE_UID)));
  await assertSucceeds(
    run2.update({
      currentTimeline: "rainy_shibuya",
      sceneCount: 2,
      affinities: { haru: 30, ren: 25, sora: 20, mika: 18 },
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Reject mismatched timeline across game modes
  await assertFails(
    run2.update({
      currentTimeline: "plaza_animas",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("endings").doc("end_1").set(validEndingPayload(ALICE_UID, "run_muertos_1", "noche_muertos")));
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("endings").doc("end_2").set(validEndingPayload(ALICE_UID, "run_kokoro_1", "kokoroverse")));
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("runs").get());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("endings").get());
});

test("Cross-user isolation: Bob cannot read or write Alice's data", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("runs").doc("run_muertos_1").set(validNocheMuertosRun(ALICE_UID)));

  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("runs").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("runs").doc("run_muertos_1").update({ sceneCount: 99 }));
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("endings").doc("end_fake").set(validEndingPayload(BOB_UID, "run_muertos_1", "noche_muertos")));
});
