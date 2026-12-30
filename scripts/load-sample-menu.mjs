// Fills an empty demo database with a made-up menu, photos, ingredients, recipes and a cashier.
// If there is a menu already, it only adds photos to sample dishes that have none.
// Start the backend first, then run: node scripts/load-sample-menu.mjs
import { randomBytes } from 'node:crypto'
import { readFileSync } from 'node:fs'

const API = process.env.POS_API ?? 'http://localhost:8080/api'
const settings = Object.fromEntries(
  readFileSync(new URL('../local.properties', import.meta.url), 'utf8')
    .split(/\r?\n/)
    .map((line) => line.match(/^\s*([A-Z_]+)\s*=(.*)$/))
    .filter(Boolean)
    .map(([, name, value]) => [name, value.trim()]),
)

function stop(message) {
  throw new Error(message)
}

let token
async function call(method, path, body) {
  const response = await fetch(API + path, {
    method,
    headers: {
      'Content-Type': Buffer.isBuffer(body) ? 'application/octet-stream' : 'application/json',
      ...(token && { Authorization: `Bearer ${token}` }),
    },
    body: Buffer.isBuffer(body) ? body : body && JSON.stringify(body),
  }).catch(() => stop(`The backend does not answer at ${API}. Start it first.`))
  const text = await response.text()
  if (!response.ok) stop(`${method} ${path} failed (${response.status}): ${text}`)
  return text ? JSON.parse(text) : null
}
const post = (path, body) => call('POST', path, body)
const put = (path, body) => call('PUT', path, body)

const photos = {
  Kottu: 'kottu',
  'Cheese Kottu': 'cheese-kottu',
  'Fried Rice': 'fried-rice',
  'Rice & Curry': 'rice-and-curry',
  Noodles: 'noodles',
  Drinks: 'cola',
  Pasta: 'pasta',
  'Nasi Goreng': 'nasi-goreng',
  'Chinese Set Menu': 'chinese-set-menu',
  'String Hopper Kottu': 'string-hopper-kottu',
}
const variantPhotos = { Drinks: { Cola: 'cola-bottle', Pepsi: 'pepsi', Sprite: 'sprite' } }
const photo = (name) => readFileSync(new URL(`sample-photos/${name}.jpg`, import.meta.url))

async function addPhotos() {
  const all = await call('GET', '/items')
  const items = all.filter((i) => photos[i.name] && !i.imageVersion)
  for (const item of items) {
    await put(`/items/${item.id}/image`, photo(photos[item.name]))
  }
  const variants = all.flatMap((i) =>
    i.variants.filter((v) => !v.imageVersion).map((v) => ({ id: v.id, file: variantPhotos[i.name]?.[v.name] })).filter((v) => v.file),
  )
  for (const { id, file } of variants) await put(`/variants/${id}/image`, photo(file))
  return items.length + variants.length
}

async function main() {
  // Protects the hotel's real data.
  if (!/^jdbc:mysql:\/\/[^/]+\/\w+_demo(\?|$)/.test(settings.DB_URL ?? '')) {
    stop('DB_URL in local.properties must name a database that ends in _demo.')
  }

  token = (await post('/auth/login', { username: settings.OWNER_USERNAME, password: settings.OWNER_PASSWORD })).token
  if ((await call('GET', '/ingredients')).length || (await call('GET', '/categories')).length) {
    console.log(`This database already has a menu. Photos added: ${await addPhotos()}.`)
    return
  }

  const cashierPassword = `cashier-${randomBytes(4).toString('hex')}`
  await post('/users', { username: 'cashier', password: cashierPassword, role: 'CASHIER' })
  await put('/settings', {
    hotelName: 'Jinadasa Hotel',
    address: '(sample address)',
    phone: '(sample phone)',
    footerMessage: 'Thank you, come again!',
    openingHours: '',
    foundedYear: null,
    cashierDiscountLimit: 10,
    fullPortionPrice: 200,
    fullPortionRecipePercent: 150,
  })

  // name, unit, warning level, opening quantity and total price, in g or pieces
  const ingredients = {}
  const purchaseDate = new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Colombo' }).format(new Date())
  for (const [name, unitType, warningLevel, quantity, totalPrice] of [
    ['Chicken', 'WEIGHT', 3000, 10000, 12000],
    ['Rice', 'WEIGHT', 10000, 50000, 11000],
    ['Rotti', 'PIECE', 40, 200, 8000],
    ['Egg', 'PIECE', 30, 120, 5400],
    ['Vegetables', 'WEIGHT', 4000, 12000, 4800],
    ['Noodles', 'WEIGHT', 2000, 8000, 4800],
    ['Cheese', 'WEIGHT', 500, 400, 1280], // starts low, to show the warning
    ['Cola 400ml', 'PIECE', 12, 48, 4800],
    ['Pepsi 400ml', 'PIECE', 12, 48, 4800],
    ['Sprite 400ml', 'PIECE', 12, 48, 4800],
  ['Pasta', 'WEIGHT', 1500, 6000, 4800],
  ['String hoppers', 'PIECE', 40, 200, 2400],
  ]) {
    const { id } = await post('/ingredients', { name, unitType, warningLevel, active: true })
    ingredients[name] = id
    await post('/purchases', { ingredientId: id, quantity, totalPrice, purchaseDate, note: 'Sample opening stock' })
  }
  const recipe = (amounts) => ({
    lines: Object.entries(amounts).map(([name, quantity]) => ({ ingredientId: ingredients[name], quantity })),
  })

  const extraIds = []
  for (const [name, price, amounts] of [
    ['Extra egg', 100, { Egg: 1 }],
    ['Extra chicken', 250, { Chicken: 80 }],
    ['Cheese', 300, { Cheese: 50 }],
  ]) {
    const { id } = await post('/extras', { name, price, active: true })
    extraIds.push(id)
    await put(`/extras/${id}/recipe`, recipe(amounts))
  }

  const kottu = { Rotti: 2, Vegetables: 60 }
  const rice = { Rice: 200, Vegetables: 40 }
  const curry = { Rice: 220, Vegetables: 150 }
  const noodles = { Noodles: 180, Vegetables: 50 }
  const pasta = { Pasta: 150, Vegetables: 40 }
  const hoppers = { 'String hoppers': 10, Vegetables: 60 }
  // category -> dish -> variant: [price, recipe]
  const menu = {
    Kottu: {
      Kottu: {
        Chicken: [900, { ...kottu, Chicken: 150 }],
        Egg: [700, { ...kottu, Egg: 2 }],
        Veg: [600, { ...kottu, Vegetables: 120 }],
      },
      'Cheese Kottu': {
        Chicken: [1300, { ...kottu, Chicken: 150, Cheese: 60 }],
        Egg: [1100, { ...kottu, Egg: 2, Cheese: 60 }],
      },
      'String Hopper Kottu': {
        Chicken: [850, { ...hoppers, Chicken: 150 }],
        Egg: [700, { ...hoppers, Egg: 2 }],
        Veg: [600, { ...hoppers, Vegetables: 120 }],
      },
    },
    Rice: {
      'Fried Rice': {
        Chicken: [850, { ...rice, Chicken: 120 }],
        Egg: [700, { ...rice, Egg: 2 }],
        Veg: [600, { ...rice, Vegetables: 100 }],
      },
      'Nasi Goreng': { Chicken: [1100, { ...rice, Chicken: 150, Egg: 1 }] },
    },
    'Rice & Curry': {
      'Rice & Curry': {
        Chicken: [550, { ...curry, Chicken: 120 }],
        Egg: [420, { ...curry, Egg: 1 }],
        Veg: [350, curry],
      },
    },
    Noodles: {
      Noodles: {
        Chicken: [850, { ...noodles, Chicken: 120 }],
        Egg: [680, { ...noodles, Egg: 2 }],
        Veg: [580, { ...noodles, Vegetables: 110 }],
      },
    },
    Pasta: {
      Pasta: {
        Chicken: [950, { ...pasta, Chicken: 120 }],
        Egg: [800, { ...pasta, Egg: 2 }],
        Veg: [700, { ...pasta, Vegetables: 100 }],
      },
    },
    'Set Menus': {
      'Chinese Set Menu': { Regular: [1500, { Rice: 150, Noodles: 100, Chicken: 200, Vegetables: 100 }] },
    },
    Drinks: {
      Drinks: {
        Cola: [160, { 'Cola 400ml': 1 }],
        Pepsi: [160, { 'Pepsi 400ml': 1 }],
        Sprite: [160, { 'Sprite 400ml': 1 }],
      },
    },
  }
  for (const [category, dishes] of Object.entries(menu)) {
    const { id: categoryId } = await post('/categories', { name: category, active: true })
    for (const [name, variants] of Object.entries(dishes)) {
      const item = await post('/items', {
        name,
        categoryId,
        active: true,
        fullPortion: !['Drinks', 'Set Menus'].includes(category),
        chooseInOrder: category === 'Drinks',
        extraIds: category === 'Drinks' ? [] : extraIds,
        variants: Object.entries(variants).map(([variant, [price]]) => ({ name: variant, price, active: true })),
      })
      for (const variant of item.variants) await put(`/variants/${variant.id}/recipe`, recipe(variants[variant.name][1]))
    }
  }
  await addPhotos()
  console.log(`The sample menu is ready.\nCashier login: cashier / ${cashierPassword}`)
}

main().catch((error) => {
  console.error(error.message)
  process.exitCode = 1
})
