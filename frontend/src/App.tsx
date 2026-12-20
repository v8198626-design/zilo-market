import { useEffect, useState, type FormEvent } from 'react';
import { Link, Route, Routes, useLocation, useNavigate, useParams } from 'react-router-dom';
import { ArrowRight, BadgeCheck, Gauge, ShieldCheck, Store, UserRound } from 'lucide-react';
import { authApi, marketplaceApi, type CatalogVariant, type User } from './api';
import { useAuth } from './useAuth';
import { Layout } from './components/Layout';
import { ProtectedRoute } from './components/RouteGuards';
import { EmptyState, ErrorState, LoadingState } from './components/States';
import { CarImage } from './components/CarImage';

function HomePage() {
  return (
    <div>
      <section className="hero">
        <div className="hero-copy">
          <span className="eyebrow">Find a car that fits your life</span>
          <h1>Buy and sell cars with complete confidence.</h1>
          <p>Explore verified listings, compare choices, and connect with trusted dealers in one place.</p>
          <div className="hero-actions">
            <Link className="button primary" to="/register">Start buying <ArrowRight size={18} /></Link>
            <Link className="button secondary" to="/dealer/register">Register as dealer</Link>
          </div>
        </div>
        <div className="hero-panel">
          <CarImage make="premium" model="car" year="2026" className="hero-car-image" alt="Premium car marketplace illustration" />
        </div>
      </section>
      <section className="feature-grid" aria-label="Marketplace features">
        <article><ShieldCheck /><h2>Verified partners</h2><p>Dealer profiles and inventory are reviewed before publication.</p></article>
        <article><Gauge /><h2>Easy comparison</h2><p>Review specifications and ownership details before making a choice.</p></article>
        <article><BadgeCheck /><h2>Transparent process</h2><p>Clear forms and account controls keep each enquiry traceable.</p></article>
      </section>
    </div>
  );
}

type LoginState = { email: string; password: string };

function LoginPage() {
  const [form, setForm] = useState<LoginState>({ email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { loginWithResponse } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError('');
    if (!form.email.includes('@')) {
      setError('Enter a valid email address.');
      return;
    }
    if (!form.password) {
      setError('Enter your password.');
      return;
    }
    setLoading(true);
    try {
      const response = await authApi.login(form);
      loginWithResponse(response);
      const target = (location.state as { from?: string } | null)?.from ?? '/profile';
      navigate(target, { replace: true });
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : 'Login failed.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="auth-page">
      <form className="auth-card" onSubmit={submit} noValidate>
        <span className="eyebrow">Welcome back</span>
        <h1>Log in</h1>
        {error && <ErrorState message={error} />}
        <label>Email address<input type="email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} autoComplete="email" /></label>
        <label>Password<input type="password" value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} autoComplete="current-password" /></label>
        <button className="button primary full" type="submit" disabled={loading}>{loading ? 'Signing in...' : 'Log in'}</button>
        <p className="form-link">New here? <Link to="/register">Create an account</Link></p>
      </form>
    </section>
  );
}

type RegisterState = { fullName: string; email: string; phone: string; password: string };

function RegisterPage() {
  const [form, setForm] = useState<RegisterState>({ fullName: '', email: '', phone: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { loginWithResponse } = useAuth();
  const navigate = useNavigate();

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError('');
    if (form.fullName.trim().length < 2) return setError('Enter your full name.');
    if (!form.email.includes('@')) return setError('Enter a valid email address.');
    if (form.password.length < 8) return setError('Password must be at least 8 characters.');
    setLoading(true);
    try {
      loginWithResponse(await authApi.register(form));
      navigate('/profile', { replace: true });
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : 'Registration failed.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="auth-page">
      <form className="auth-card" onSubmit={submit} noValidate>
        <span className="eyebrow">Create your account</span><h1>Register</h1>
        {error && <ErrorState message={error} />}
        <label>Full name<input value={form.fullName} onChange={(event) => setForm({ ...form, fullName: event.target.value })} autoComplete="name" /></label>
        <label>Email address<input type="email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} autoComplete="email" /></label>
        <label>Phone number<input type="tel" value={form.phone} onChange={(event) => setForm({ ...form, phone: event.target.value })} autoComplete="tel" /></label>
        <label>Password<input type="password" value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} autoComplete="new-password" /></label>
        <button className="button primary full" type="submit" disabled={loading}>{loading ? 'Creating account...' : 'Create account'}</button>
        <p className="form-link">Already registered? <Link to="/login">Log in</Link></p>
      </form>
    </section>
  );
}

type DealerState = RegisterState & { businessName: string; registrationNumber: string; city: string; address: string };

function DealerRegisterPage() {
  const [form, setForm] = useState<DealerState>({
    fullName: '', email: '', phone: '', password: '', businessName: '', registrationNumber: '', city: '', address: '',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { loginWithResponse } = useAuth();
  const navigate = useNavigate();

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError('');
    if (form.fullName.trim().length < 2) return setError('Enter the account holder name.');
    if (!form.email.includes('@')) return setError('Enter a valid email address.');
    if (form.password.length < 8) return setError('Password must be at least 8 characters.');
    if (!form.businessName.trim()) return setError('Enter the dealership name.');
    if (!form.city.trim()) return setError('Enter the dealer city.');
    setLoading(true);
    try {
      loginWithResponse(await authApi.registerDealer(form));
      navigate('/dealer/dashboard', { replace: true });
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : 'Dealer registration failed.');
    } finally {
      setLoading(false);
    }
  }

  function field(key: keyof DealerState, label: string, type = 'text', required = false) {
    return <label>{label}<input type={type} required={required} value={form[key]} onChange={(event) => setForm({ ...form, [key]: event.target.value })} /></label>;
  }

  return (
    <section className="auth-page wide">
      <form className="auth-card dealer-form" onSubmit={submit} noValidate>
        <span className="eyebrow">Dealer onboarding</span><h1>Register your dealership</h1>
        {error && <ErrorState message={error} />}
        <div className="form-grid">
          {field('fullName', 'Account holder name')}
          {field('email', 'Email address', 'email')}
          {field('phone', 'Phone number', 'tel')}
          {field('password', 'Password', 'password')}
          {field('businessName', 'Dealership name', 'text', true)}
          {field('registrationNumber', 'Registration number')}
          {field('city', 'City', 'text', true)}
          {field('address', 'Address')}
        </div>
        <button className="button primary full" type="submit" disabled={loading}>{loading ? 'Submitting...' : 'Submit dealer registration'}</button>
      </form>
    </section>
  );
}

function ProfilePage() {
  const [profile, setProfile] = useState<User | null>(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();

  useEffect(() => {
    authApi.me()
      .then(setProfile)
      .catch((caught: unknown) => setError(caught instanceof Error ? caught.message : 'Could not load profile'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingState text="Loading profile..." />;
  if (error) return <ErrorState message={error} onRetry={() => window.location.reload()} />;
  if (!profile) return <EmptyState title="No profile found" text="Sign in to view account details." />;

  return (
    <section className="dashboard-page">
      <div className="page-heading"><span className="eyebrow">My account</span><h1>Profile</h1></div>
      <div className="profile-card">
        <div className="profile-avatar"><UserRound /></div>
        <div><h2>{profile.fullName}</h2><p>{profile.email}</p><p>{profile.phone || 'Phone not provided'}</p></div>
        <div className="role-list">{profile.roles.map((role) => <span key={role}>{role}</span>)}</div>
        {user?.roles.includes('DEALER') && <Link className="button secondary" to="/dealer/dashboard">Open dealer dashboard</Link>}
      </div>
    </section>
  );
}

function DealerDashboardPage() {
  const [metrics,setMetrics]=useState<Record<string,number>|null>(null);
  const [leads,setLeads]=useState<Array<Record<string,unknown>>>([]);
  const [error,setError]=useState('');
  useEffect(()=>{Promise.all([marketplaceApi.dealerDashboard(),marketplaceApi.dealerLeads()]).then(([m,l])=>{setMetrics(m);setLeads(l);}).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load dealer workspace'));},[]);
  if(error)return <section className="dashboard-page"><ErrorState message={error} onRetry={()=>window.location.reload()}/></section>;
  if(!metrics)return <section className="dashboard-page"><LoadingState text="Loading dealer workspace..."/></section>;
  return <section className="dashboard-page"><div className="page-heading"><span className="eyebrow">Dealer workspace</span><h1>Dashboard</h1></div><div className="metric-grid"><article><span>Inventory</span><strong>{metrics.inventoryCount}</strong></article><article><span>Leads</span><strong>{metrics.leadCount}</strong></article><article><span>Test drives</span><strong>{metrics.testDriveCount}</strong></article><article><span>Bookings</span><strong>{metrics.bookingCount}</strong></article></div><h2>Recent leads</h2>{leads.length===0?<EmptyState title="No leads" text="New customer enquiries will appear here."/>:<div className="table-card"><table><thead><tr><th>Name</th><th>Phone</th><th>Type</th><th>Status</th></tr></thead><tbody>{leads.map(lead=><tr key={String(lead.id)}><td>{String(lead.fullName)}</td><td>{String(lead.phone)}</td><td>{String(lead.type)}</td><td>{String(lead.status)}</td></tr>)}</tbody></table></div>}</section>;
}

function AdminPage() {
  const [users,setUsers]=useState<Array<Record<string,unknown>>>([]);
  const [dealers,setDealers]=useState<Array<Record<string,unknown>>>([]);
  const [leads,setLeads]=useState<Array<Record<string,unknown>>>([]);
  const [error,setError]=useState('');
  useEffect(()=>{Promise.all([marketplaceApi.adminUsers(),marketplaceApi.adminDealers(),marketplaceApi.adminLeads()]).then(([u,d,l])=>{setUsers(u);setDealers(d);setLeads(l);}).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load admin data'));},[]);
  if(error)return <section className="dashboard-page"><ErrorState message={error} onRetry={()=>window.location.reload()}/></section>;
  return <section className="dashboard-page"><div className="page-heading"><span className="eyebrow">Administration</span><h1>Admin panel</h1></div><div className="metric-grid"><article><span>Users</span><strong>{users.length}</strong></article><article><span>Dealers</span><strong>{dealers.length}</strong></article><article><span>Leads</span><strong>{leads.length}</strong></article></div><h2>Users</h2>{users.length===0?<EmptyState title="No users" text="No registered accounts are available."/>:<div className="table-card"><table><thead><tr><th>Name</th><th>Email</th><th>Status</th></tr></thead><tbody>{users.map(user=><tr key={String(user.id)}><td>{String(user.fullName)}</td><td>{String(user.email)}</td><td>{user.enabled?'Enabled':'Disabled'}</td></tr>)}</tbody></table></div>}<h2>Dealer registrations</h2>{dealers.length===0?<EmptyState title="No dealers" text="No dealer profiles are registered."/>:<div className="table-card"><table><thead><tr><th>Business</th><th>City</th><th>Approval</th></tr></thead><tbody>{dealers.map(dealer=><tr key={String(dealer.id)}><td>{String(dealer.businessName)}</td><td>{String(dealer.city)}</td><td>{dealer.approved?'Approved':'Pending'}</td></tr>)}</tbody></table></div>}</section>;
}

function AccessDeniedPage() {
  return <section className="simple-page"><Store /><h1>Access denied</h1><p>You do not have permission to open this page.</p><Link className="button primary" to="/">Return home</Link></section>;
}

function NotFoundPage() {
  return <section className="simple-page"><h1>Page not found</h1><p>The address you entered does not exist.</p><Link className="button primary" to="/">Return home</Link></section>;
}

function NewCarsPage() {
  const [brands,setBrands]=useState<Array<{id:number;name:string;slug:string}>>([]);
  const [models,setModels]=useState<Array<Record<string,unknown>>>([]);
  const [brandId,setBrandId]=useState('');
  const [query,setQuery]=useState('');
  const [loading,setLoading]=useState(true);
  const [error,setError]=useState('');
  async function load(nextBrand=brandId,nextQuery=query){
    setLoading(true);setError('');
    try{
      const [brandData,modelData]=await Promise.all([marketplaceApi.brands(),marketplaceApi.models(nextBrand,nextQuery,500)]);
      setBrands(brandData);setModels(modelData.content);
    }catch(caught){setError(caught instanceof Error?caught.message:'Could not load new cars');}
    finally{setLoading(false);}
  }
  useEffect(()=>{
    Promise.all([marketplaceApi.brands(),marketplaceApi.models(undefined,undefined,500)])
      .then(([brandData,modelData])=>{
        setBrands(brandData);
        setModels(modelData.content);
        setLoading(false);
      })
      .catch(caught=>{
        setError(caught instanceof Error?caught.message:'Could not load new cars');
        setLoading(false);
      });
  },[]);
  return <section className="catalog-page">
    <div className="page-heading"><span className="eyebrow">New cars</span><h1>Find your next car</h1></div>
    <div className="filter-bar">
      <input aria-label="Search models" value={query} onChange={event=>setQuery(event.target.value)} />
      <select aria-label="Brand" value={brandId} onChange={event=>setBrandId(event.target.value)}>
        <option value="">All brands</option>{brands.map(brand=><option key={brand.id} value={brand.id}>{brand.name}</option>)}
      </select>
      <button className="button primary" type="button" onClick={()=>load()}>Search</button>
    </div>
    {loading?<LoadingState text="Loading models..."/>:error?<ErrorState message={error} onRetry={()=>load()} />:models.length===0?<EmptyState title="No models found" text="Change the filters and search again."/>:
      <div className="car-grid">{models.map(model=>{
        const name=String(model.name??'Car model');const slug=String(model.slug??'');const brand=model.brand as {name:string}|undefined;
        const indicative=Number(model.indicativeStartPrice);
        const priceText=Number.isFinite(indicative)&&indicative>0?`Starts at ₹${indicative.toLocaleString('en-IN')}${model.priceIsApprox?' (approx.)':''}`:'Price availability dependent';
        const category=String(model.category??model.bodyType??'Passenger car');
        return <article className="car-card" key={String(model.id)}>
          <div className="card-image">
            <CarImage
              make={brand?.name}
              model={name}
              slug={slug}
              year={String(model.launchYear ?? '')}
              bodyType={String(model.bodyType ?? 'suv')}
              imageUrl={typeof model.imageUrl === 'string' ? model.imageUrl : undefined}
              imageSource={typeof model.imageSource === 'string' ? model.imageSource : undefined}
              alt={`${brand?.name ?? ''} ${name}`}
            />
          </div>
          <div className="card-body"><span>{brand?.name??'Original brand'}{model.isElectric === true?' · Electric':''}</span><h2>{name}</h2><p>{category}</p><strong>{priceText}</strong>{model.priceNote != null?<small>{String(model.priceNote)}</small>:null}<Link className="button secondary" to={`/new-cars/${slug}`}>View details</Link></div>
        </article>;
      })}</div>}
  </section>;
}

function NewCarDetailPage(){
  const [variants,setVariants]=useState<CatalogVariant[]>([]);
  const [model,setModel]=useState<Record<string,unknown>|null>(null);
  const [error,setError]=useState('');
  const [fuelFilter,setFuelFilter]=useState('');
  const [transmissionFilter,setTransmissionFilter]=useState('');
  const routeParams=useParams<{slug?:string;model?:string}>();
  const slug=routeParams.model??routeParams.slug??'';
  useEffect(()=>{Promise.all([marketplaceApi.model(slug),marketplaceApi.modelVariants(slug)]).then(([m,v])=>{setModel(m);setVariants(v);}).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load model'));},[slug]);
  if(error)return <section className="catalog-page"><ErrorState message={error}/></section>;
  if(!model)return <section className="catalog-page"><LoadingState text="Loading model..."/></section>;
  const brand=model.brand as {name:string}|undefined;
  const brandName=brand?.name??'Car';
  const modelName=String(model.name??'Model');
  const category=String(model.category??model.bodyType??'Passenger car');
  const isElectric=model.isElectric===true;
  const fuels=Array.from(new Set(variants.map(variant=>variant.fuelType))).sort();
  const transmissions=Array.from(new Set(variants
    .filter(variant=>!fuelFilter||variant.fuelType===fuelFilter)
    .map(variant=>variant.transmission))).sort();
  const filteredVariants=variants.filter(variant=>
    (!fuelFilter||variant.fuelType===fuelFilter)&&
    (!transmissionFilter||variant.transmission===transmissionFilter));
  const pricedVariants=variants.map(variant=>variant.exShowroomPrice).filter((price):price is number=>price!==null&&price>0);
  const startingPrice=Number(model.indicativeStartPrice)>0
    ?Number(model.indicativeStartPrice)
    :pricedVariants.length>0?Math.min(...pricedVariants):null;
  const maxPower=variants.reduce<number|null>((max,variant)=>variant.powerBhp===null||variant.powerBhp<=0?max:Math.max(max??0,variant.powerBhp),null);
  const seatOptions=Array.from(new Set(variants.map(variant=>variant.seating).filter((seats):seats is number=>seats!==null))).sort((a,b)=>a-b);
  const enquiryMessage=`I’m interested in the ${brandName} ${modelName}. Please share availability and pricing.`;
  const specs=(variant:CatalogVariant)=>[
    ['Fuel',variant.fuelType],
    ['Transmission',variant.transmission],
    ['Engine',variant.engineCc===null||variant.engineCc<=0?(isElectric?'Electric':'—'):`${variant.engineCc.toLocaleString('en-IN')} cc`],
    ['Power',variant.powerBhp===null||variant.powerBhp<=0?'—':`${variant.powerBhp} bhp${variant.powerRpm?` @ ${variant.powerRpm.toLocaleString('en-IN')} rpm`:''}`],
    ['Torque',variant.torqueNm===null||variant.torqueNm<=0?'—':`${variant.torqueNm} Nm${variant.torqueRpm?` @ ${variant.torqueRpm.toLocaleString('en-IN')} rpm`:''}`],
    ['Drivetrain',variant.drivetrain??'—'],
    ['Dimensions',variant.lengthMm&&variant.widthMm&&variant.heightMm?`${variant.lengthMm} × ${variant.widthMm} × ${variant.heightMm} mm`:'—'],
    ['Seating',variant.seating===null?'—':`${variant.seating} seats`],
    ['Fuel tank',variant.fuelTankL===null||variant.fuelTankL<=0?'—':`${variant.fuelTankL} L`],
    ['Mileage',variant.mileageKmpl===null||variant.mileageKmpl<=0?'—':`${variant.mileageKmpl} kmpl`],
  ] as const;
  return <section className="catalog-page car-detail-page">
    <nav className="detail-breadcrumbs" aria-label="Breadcrumb">
      <Link to="/new-cars">New cars</Link><span aria-hidden="true">/</span><span>{brandName}</span><span aria-hidden="true">/</span><span>{modelName}</span>
    </nav>
    <div className="car-detail-hero">
      <div className="detail-gallery">
        <div className="detail-image">
          <CarImage
            make={brandName}
            model={modelName}
            slug={slug}
            year={String(model.launchYear ?? '')}
            bodyType={String(model.bodyType ?? 'suv')}
            imageUrl={typeof model.imageUrl === 'string' ? model.imageUrl : undefined}
            imageSource={typeof model.imageSource === 'string' ? model.imageSource : undefined}
            alt={`${brandName} ${modelName}`}
          />
        </div>
      </div>
      <div className="detail-summary">
        <span className="eyebrow">New car overview</span>
        <h1>{brandName} {modelName}</h1>
        <div className="detail-tags"><span>{category}</span>{isElectric&&<span>Electric</span>}{model.launchYear!=null&&<span>{String(model.launchYear)} model</span>}</div>
        <p className="detail-description">
          Explore {brandName} {modelName} variants, available powertrains, and specifications.
          {model.priceNote!=null?` ${String(model.priceNote)}`:''}
        </p>
        <div className="detail-price-panel">
          <span>Ex-showroom price</span>
          {startingPrice===null
            ?<strong>Price availability dependent</strong>
            :<strong>Starts at ₹{startingPrice.toLocaleString('en-IN')}{model.priceIsApprox===true?' (approx.)':''}</strong>}
          <small>Final on-road price may vary by city, taxes, and selected variant.</small>
        </div>
        <div className="detail-actions">
          <Link className="button primary" to="/enquiry" state={{message:enquiryMessage}}>Request price details</Link>
          <a className="button secondary" href="#variants">Explore variants</a>
        </div>
      </div>
    </div>

    <div className="detail-content-grid">
      <section className="quick-insights" aria-labelledby="insights-heading">
        <div className="detail-section-heading">
          <div><span className="eyebrow">At a glance</span><h2 id="insights-heading">{brandName} {modelName} quick insights</h2></div>
          <BadgeCheck aria-hidden="true"/>
        </div>
        <div className="insight-grid">
          <article><span>Available variants</span><strong>{variants.length||'—'}</strong><small>Listed in this catalog</small></article>
          <article><span>Fuel options</span><strong>{fuels.length?fuels.join(' · '):'—'}</strong><small>Based on listed variants</small></article>
          <article><span>Transmission</span><strong>{transmissions.length?transmissions.join(' · '):'—'}</strong><small>Available configurations</small></article>
          <article><span>Power</span><strong>{maxPower===null?'—':`Up to ${maxPower} bhp`}</strong><small>For variants with power data</small></article>
        </div>
        {seatOptions.length>0&&<p className="insight-note">Seating options: {seatOptions.map(seats=>`${seats} seats`).join(' · ')}</p>}
      </section>
      <aside className="emi-promo">
        <span className="eyebrow">Plan your purchase</span>
        <h2>Estimate your monthly EMI</h2>
        <p>Use the EMI calculator to explore a monthly payment estimate for your budget.</p>
        <Link className="button secondary" to="/emi-calculator">Open EMI calculator <ArrowRight size={16}/></Link>
      </aside>
    </div>

    <section className="variant-section" id="variants" aria-labelledby="variants-heading">
      <div className="detail-section-heading">
        <div><span className="eyebrow">Prices and specifications</span><h2 id="variants-heading">Variants and prices</h2></div>
        <span className="variant-count">{filteredVariants.length} of {variants.length} variants</span>
      </div>
      <div className="variant-filters">
        <div className="fuel-tabs" aria-label="Filter by fuel">
          <button type="button" aria-pressed={!fuelFilter} onClick={()=>{setFuelFilter('');setTransmissionFilter('');}}>All</button>
          {fuels.map(fuel=><button type="button" aria-pressed={fuelFilter===fuel} key={fuel} onClick={()=>{setFuelFilter(fuel);setTransmissionFilter('');}}>{fuel}</button>)}
        </div>
        <div className="transmission-tabs" aria-label="Filter by transmission">
          <button type="button" aria-pressed={!transmissionFilter} onClick={()=>setTransmissionFilter('')}>All transmissions</button>
          {transmissions.map(transmission=><button type="button" aria-pressed={transmissionFilter===transmission} key={transmission} onClick={()=>setTransmissionFilter(transmission)}>{transmission}</button>)}
        </div>
      </div>
      {variants.length===0
        ?<EmptyState title="No variants" text="No variants are available for this model."/>
        :filteredVariants.length===0
          ?<EmptyState title="No matching variants" text="Change the fuel or transmission filters."/>
          :<div className="variant-list">{filteredVariants.map(variant=><article className="variant-row" key={variant.id}>
            <div className="variant-main">
              <div><h3>{variant.name}</h3><p>{variant.fuelType} · {variant.transmission}{variant.engineCc===null||variant.engineCc<=0?'':` · ${variant.engineCc.toLocaleString('en-IN')} cc`}{variant.mileageKmpl===null||variant.mileageKmpl<=0?'':` · ${variant.mileageKmpl} kmpl`}</p></div>
              <div className="variant-price"><span>Ex-showroom</span><strong>{variant.exShowroomPrice===null?'Price unavailable':`₹${variant.exShowroomPrice.toLocaleString('en-IN')}`}</strong></div>
            </div>
            <details className="variant-details">
              <summary>View full specifications</summary>
              <dl>{specs(variant).map(([label,value])=><div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}</dl>
            </details>
          </article>)}</div>}
    </section>
  </section>;
}

function UsedCarsPage(){
  const [cars,setCars]=useState<Array<Record<string,unknown>>>([]);
  const [cities,setCities]=useState<Array<{name:string}>>([]);
  const [city,setCity]=useState('');
  const [brand,setBrand]=useState('');
  const [fuel,setFuel]=useState('');
  const [loading,setLoading]=useState(true);
  const [error,setError]=useState('');
  async function load(){
    setLoading(true);setError('');
    const params=new URLSearchParams();
    if(city)params.set('city',city);if(brand)params.set('brand',brand);if(fuel)params.set('fuel',fuel);
    try{const [usedData,cityData]=await Promise.all([marketplaceApi.usedCars(params.size?`?${params}`:''),marketplaceApi.cities()]);setCars(usedData.content);setCities(cityData);}catch(caught){setError(caught instanceof Error?caught.message:'Could not load used cars');}finally{setLoading(false);}
  }
  useEffect(()=>{
    Promise.all([marketplaceApi.usedCars(),marketplaceApi.cities()])
      .then(([usedData,cityData])=>{
        setCars(usedData.content);
        setCities(cityData);
        setLoading(false);
      })
      .catch(caught=>{
        setError(caught instanceof Error?caught.message:'Could not load used cars');
        setLoading(false);
      });
  },[]);
  return <section className="catalog-page"><div className="page-heading"><span className="eyebrow">Used cars</span><h1>Certified pre-owned selection</h1></div>
    <div className="filter-bar"><select aria-label="City" value={city} onChange={event=>setCity(event.target.value)}><option value="">All cities</option>{cities.map(c=><option key={c.name}>{c.name}</option>)}</select><input aria-label="Brand" value={brand} onChange={event=>setBrand(event.target.value)} /><select aria-label="Fuel" value={fuel} onChange={event=>setFuel(event.target.value)}><option value="">All fuels</option><option>Petrol</option><option>Diesel</option><option>Electric</option></select><button className="button primary" type="button" onClick={load}>Filter</button></div>
    {loading?<LoadingState text="Loading used cars..."/>:error?<ErrorState message={error} onRetry={load}/>:cars.length===0?<EmptyState title="No listings found" text="Change filters to see more used cars."/>:<div className="car-grid">{cars.map(car=><article className="car-card" key={String(car.id)}><div className="card-image"><CarImage make={String(car.brand)} model={String(car.modelName)} year={String(car.manufactureYear ?? '')} alt={String(car.title)} /></div><div className="card-body"><span>{String(car.brand)} · {String(car.manufactureYear)}</span><h2>{String(car.title)}</h2><p>{String(car.kilometers)} km · {String(car.fuelType)} · {String(car.transmission)}</p><strong>₹{Number(car.price).toLocaleString('en-IN')}</strong><Link className="button secondary" to={`/used-cars/${String(car.slug)}`}>View listing</Link></div></article>)}</div>}
  </section>;
}

function UsedCarDetailPage(){
  const slug=window.location.pathname.split('/').filter(Boolean).pop()??'';
  const [car,setCar]=useState<Record<string,unknown>|null>(null);const [error,setError]=useState('');
  useEffect(()=>{marketplaceApi.usedCar(slug).then(setCar).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load listing'));},[slug]);
  if(error)return <section className="catalog-page"><ErrorState message={error}/></section>;if(!car)return <section className="catalog-page"><LoadingState text="Loading listing..."/></section>;
  return (
    <section className="catalog-page">
      <div className="detail-heading">
        <div>
          <span className="eyebrow">Used car</span>
          <h1>{String(car.title)}</h1>
          <p>{String(car.city)} · {String(car.manufactureYear)} · {String(car.kilometers)} km</p>
          <h2>₹{Number(car.price).toLocaleString('en-IN')}</h2>
        </div>
        <div className="detail-image">
          <CarImage make={String(car.brand)} model={String(car.modelName)} year={String(car.manufactureYear ?? '')} alt={String(car.title)} />
        </div>
      </div>
      <div className="detail-copy">
        <h2>Vehicle overview</h2>
        <p>{String(car.description)}</p>
        <div className="feature-grid compact">
          <article><strong>Fuel</strong><p>{String(car.fuelType)}</p></article>
          <article><strong>Transmission</strong><p>{String(car.transmission)}</p></article>
          <article><strong>Owners</strong><p>{String(car.owners)}</p></article>
        </div>
      </div>
    </section>
  );
}

function ComparePage(){
  const [selected,setSelected]=useState<number[]>([]);const [variants,setVariants]=useState<Array<Record<string,unknown>>>([]);const [error,setError]=useState('');
  async function compare(){if(selected.length<2){setError('Select at least two variants');return;}try{setVariants(await marketplaceApi.compare(selected));setError('');}catch(caught){setError(caught instanceof Error?caught.message:'Could not compare variants');}}
  return <section className="catalog-page"><div className="page-heading"><span className="eyebrow">Compare</span><h1>Compare car variants</h1></div>{error&&<ErrorState message={error}/>}<p>Compare variants from the server by entering two to four variant IDs.</p><label>Variant IDs (comma separated)<input onChange={event=>setSelected(event.target.value.split(',').map(v=>Number(v.trim())).filter(Number.isFinite))}/></label><button className="button primary" type="button" onClick={compare}>Compare</button>{variants.length>0&&<div className="table-card"><table><thead><tr><th>Variant</th><th>Price</th><th>Fuel</th><th>Transmission</th><th>Mileage</th></tr></thead><tbody>{variants.map(v=><tr key={String(v.id)}><td>{String(v.name)}</td><td>₹{Number(v.exShowroomPrice).toLocaleString('en-IN')}</td><td>{String(v.fuelType)}</td><td>{String(v.transmission)}</td><td>{String(v.mileageKmpl)}</td></tr>)}</tbody></table></div>}</section>;
}

function EmiPage(){
  const [principal,setPrincipal]=useState('1000000');
  const [rate,setRate]=useState('9');
  const [tenure,setTenure]=useState('60');
  const [result,setResult]=useState<Record<string,unknown>|null>(null);
  const [error,setError]=useState('');
  async function calculate(event:FormEvent){event.preventDefault();setError('');
    try{setResult(await marketplaceApi.emi(Number(principal),Number(rate),Number(tenure)));}catch(caught){setError(caught instanceof Error?caught.message:'Could not calculate EMI');}
  }
  return <section className="catalog-page"><div className="page-heading"><span className="eyebrow">Finance</span><h1>EMI calculator</h1></div><form className="auth-card emi-card" onSubmit={calculate}>{error&&<ErrorState message={error}/>}<label>Loan amount ₹<input type="number" min="1" value={principal} onChange={e=>setPrincipal(e.target.value)} /></label><label>Annual interest (%)<input type="number" min="0" step="0.1" value={rate} onChange={e=>setRate(e.target.value)} /></label><label>Tenure (months)<input type="number" min="1" value={tenure} onChange={e=>setTenure(e.target.value)} /></label><button className="button primary" type="submit">Calculate EMI</button></form>{result&&<div className="metric-grid"><article><span>Monthly EMI</span><strong>₹{Number(result.monthlyPayment).toLocaleString('en-IN')}</strong></article><article><span>Total payment</span><strong>₹{Number(result.totalPayment).toLocaleString('en-IN')}</strong></article><article><span>Total interest</span><strong>₹{Number(result.totalInterest).toLocaleString('en-IN')}</strong></article></div>}</section>;
}

function LeadPage(){
  const location=useLocation();
  const initialMessage=(location.state as {message?:unknown}|null)?.message;
  const [form,setForm]=useState({fullName:'',email:'',phone:'',city:'',message:typeof initialMessage==='string'?initialMessage:''});
  const [success,setSuccess]=useState('');const [error,setError]=useState('');const [loading,setLoading]=useState(false);
  async function submit(event:FormEvent){event.preventDefault();setError('');setSuccess('');if(!form.fullName.trim()||!form.phone.trim()){setError('Name and phone are required');return;}setLoading(true);try{await marketplaceApi.generalLead(form);setSuccess('Your enquiry has been submitted.');setForm({fullName:'',email:'',phone:'',city:'',message:''});}catch(caught){setError(caught instanceof Error?caught.message:'Could not submit enquiry');}finally{setLoading(false);}}
  return <section className="auth-page"><form className="auth-card" onSubmit={submit}>{success&&<div className="state-card"><strong>{success}</strong></div>}{error&&<ErrorState message={error}/>}<span className="eyebrow">Sales enquiry</span><h1>Talk to an expert</h1><label>Full name<input value={form.fullName} onChange={e=>setForm({...form,fullName:e.target.value})}/></label><label>Email<input type="email" value={form.email} onChange={e=>setForm({...form,email:e.target.value})}/></label><label>Phone<input type="tel" value={form.phone} onChange={e=>setForm({...form,phone:e.target.value})}/></label><label>City<input value={form.city} onChange={e=>setForm({...form,city:e.target.value})}/></label><label>Message<textarea value={form.message} onChange={e=>setForm({...form,message:e.target.value})}/></label><button className="button primary" type="submit" disabled={loading}>{loading?'Submitting...':'Submit enquiry'}</button></form></section>;
}

function PlansPage(){
  const [plans,setPlans]=useState<Array<Record<string,unknown>>>([]);const [error,setError]=useState('');
  useEffect(()=>{marketplaceApi.plans().then(setPlans).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load plans'));},[]);
  return <section className="catalog-page"><div className="page-heading"><span className="eyebrow">Dealer plans</span><h1>Choose a subscription</h1></div>{error?<ErrorState message={error}/>:plans.length===0?<EmptyState title="No plans" text="Subscription plans are currently unavailable."/>:<div className="plan-grid">{plans.map(plan=><article key={String(plan.id)}><h2>{String(plan.name)}</h2><strong>₹{Number(plan.monthlyPrice).toLocaleString('en-IN')} / month</strong><p>{String(plan.listingLimit)} listings · {String(plan.leadLimit)} leads</p><p>{String(plan.features)}</p><button className="button primary" type="button">Choose plan</button></article>)}</div>}</section>;
}

function AiPage(){
  const [suggestions,setSuggestions]=useState<string[]>([]);const [message,setMessage]=useState('');const [reply,setReply]=useState('');
  const [error,setError]=useState('');useEffect(()=>{marketplaceApi.aiSuggestions().then(setSuggestions).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load suggestions'));},[]);
  async function send(event:FormEvent){event.preventDefault();if(!message.trim()){setError('Enter a question');return;}try{setReply(String((await marketplaceApi.aiChat(message)).reply));setError('');}catch(caught){setError(caught instanceof Error?caught.message:'Could not get a response');}}
  return <section className="auth-page"><div className="auth-card ai-card">{error&&<ErrorState message={error}/>}<span className="eyebrow">Car assistant</span><h1>How can we help?</h1><div className="suggestion-grid">{suggestions.map(suggestion=><button className="button secondary" type="button" key={suggestion} onClick={()=>setMessage(suggestion)}>{suggestion}</button>)}</div>{reply&&<div className="state-card"><strong>Assistant</strong><span>{reply}</span></div>}<form onSubmit={send}><label>Your question<input value={message} onChange={e=>setMessage(e.target.value)}/></label><button className="button primary full" type="submit">Ask assistant</button></form></div></section>;
}

function DealerLeadsPage(){
  const [leads,setLeads]=useState<Array<Record<string,unknown>>>([]);const [error,setError]=useState('');
  useEffect(()=>{marketplaceApi.dealerLeads().then(setLeads).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load leads'));},[]);
  return <section className="dashboard-page"><div className="page-heading"><span className="eyebrow">CRM</span><h1>Customer leads</h1></div>{error?<ErrorState message={error}/>:leads.length===0?<EmptyState title="No leads" text="New enquiries will appear in this CRM inbox."/>:<div className="table-card"><table><thead><tr><th>Name</th><th>Phone</th><th>City</th><th>Type</th><th>Status</th></tr></thead><tbody>{leads.map(lead=><tr key={String(lead.id)}><td>{String(lead.fullName)}</td><td>{String(lead.phone)}</td><td>{String(lead.city??'Not specified')}</td><td>{String(lead.type)}</td><td>{String(lead.status)}</td></tr>)}</tbody></table></div>}</section>;
}

function DealerTestDrivesPage(){
  const [drives,setDrives]=useState<Array<Record<string,unknown>>>([]);const [error,setError]=useState('');
  useEffect(()=>{marketplaceApi.dealerTestDrives().then(setDrives).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load test drives'));},[]);
  return <section className="dashboard-page"><div className="page-heading"><span className="eyebrow">Appointments</span><h1>Test drives</h1></div>{error?<ErrorState message={error}/>:drives.length===0?<EmptyState title="No test drives" text="Scheduled test drives will appear here."/>:<div className="table-card"><table><thead><tr><th>Customer</th><th>Phone</th><th>City</th><th>Schedule</th><th>Status</th></tr></thead><tbody>{drives.map(drive=><tr key={String(drive.id)}><td>{String(drive.customerName)}</td><td>{String(drive.phone)}</td><td>{String(drive.city)}</td><td>{String(drive.scheduledAt)}</td><td>{String(drive.status)}</td></tr>)}</tbody></table></div>}</section>;
}

function DealerBookingsPage(){
  const [bookings,setBookings]=useState<Array<Record<string,unknown>>>([]);const [error,setError]=useState('');
  useEffect(()=>{marketplaceApi.dealerBookings().then(setBookings).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load bookings'));},[]);
  return <section className="dashboard-page"><div className="page-heading"><span className="eyebrow">Bookings</span><h1>Booking management</h1></div>{error?<ErrorState message={error}/>:bookings.length===0?<EmptyState title="No bookings" text="Vehicle bookings will appear here."/>:<div className="table-card"><table><thead><tr><th>Customer</th><th>Phone</th><th>Amount</th><th>Status</th></tr></thead><tbody>{bookings.map(booking=><tr key={String(booking.id)}><td>{String(booking.customerName)}</td><td>{String(booking.phone)}</td><td>₹{Number(booking.amount).toLocaleString('en-IN')}</td><td>{String(booking.status)}</td></tr>)}</tbody></table></div>}</section>;
}

function SubscriptionPage(){
  const [subscription,setSubscription]=useState<Record<string,unknown>|null>(null);const [error,setError]=useState('');
  useEffect(()=>{marketplaceApi.dealerSubscription().then(setSubscription).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load subscription'));},[]);
  return <section className="dashboard-page"><div className="page-heading"><span className="eyebrow">Billing</span><h1>Subscription</h1></div>{error?<ErrorState message={error}/>:!subscription?<LoadingState text="Loading subscription..."/>:<div className="profile-card"><div><h2>{String(subscription.status)}</h2><p>{String((subscription.plan as Record<string,unknown>|undefined)?.name??'No plan')}</p><p>Expires {String(subscription.expiresAt)}</p></div><Link className="button primary" to="/dealer/plans">Change plan</Link></div>}</section>;
}

function AdminLeadsPage(){
  const [leads,setLeads]=useState<Array<Record<string,unknown>>>([]);const [error,setError]=useState('');
  useEffect(()=>{marketplaceApi.adminLeads().then(setLeads).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load leads'));},[]);
  return <section className="dashboard-page"><div className="page-heading"><span className="eyebrow">Admin</span><h1>All leads</h1></div>{error?<ErrorState message={error}/>:leads.length===0?<EmptyState title="No leads" text="No customer enquiries have been submitted."/>:<div className="table-card"><table><thead><tr><th>Name</th><th>Phone</th><th>Type</th><th>Status</th></tr></thead><tbody>{leads.map(lead=><tr key={String(lead.id)}><td>{String(lead.fullName)}</td><td>{String(lead.phone)}</td><td>{String(lead.type)}</td><td>{String(lead.status)}</td></tr>)}</tbody></table></div>}</section>;
}

function AdminPaymentsPage(){
  const [payments,setPayments]=useState<Array<Record<string,unknown>>>([]);const [error,setError]=useState('');
  useEffect(()=>{marketplaceApi.adminPayments().then(setPayments).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load payments'));},[]);
  return <section className="dashboard-page"><div className="page-heading"><span className="eyebrow">Admin</span><h1>Payments</h1></div>{error?<ErrorState message={error}/>:payments.length===0?<EmptyState title="No payments" text="No payment events have been recorded."/>:<div className="table-card"><table><thead><tr><th>Payment</th><th>Provider</th><th>Amount</th><th>Status</th></tr></thead><tbody>{payments.map(payment=><tr key={String(payment.id)}><td>{String(payment.id)}</td><td>{String(payment.provider)}</td><td>₹{Number(payment.amount).toLocaleString('en-IN')}</td><td>{String(payment.status)}</td></tr>)}</tbody></table></div>}</section>;
}

function AdminAuditPage(){
  const [events,setEvents]=useState<Array<Record<string,unknown>>>([]);const [error,setError]=useState('');
  useEffect(()=>{marketplaceApi.adminAudit().then(setEvents).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load audit log'));},[]);
  return <section className="dashboard-page"><div className="page-heading"><span className="eyebrow">Admin</span><h1>Audit log</h1></div>{error?<ErrorState message={error}/>:events.length===0?<EmptyState title="No audit events" text="Administrative actions will be recorded here."/>:<div className="table-card"><table><thead><tr><th>Action</th><th>Entity</th><th>Time</th></tr></thead><tbody>{events.map((event,index)=><tr key={index}><td>{String(event.action)}</td><td>{String(event.entityType)}</td><td>{String(event.createdAt)}</td></tr>)}</tbody></table></div>}</section>;
}

function AssetsPage(){
  const [asset,setAsset]=useState<Record<string,unknown>|null>(null);const [voice,setVoice]=useState<Record<string,unknown>|null>(null);const [error,setError]=useState('');
  useEffect(()=>{Promise.all([marketplaceApi.assets360(),marketplaceApi.voiceStatus()]).then(([a,v])=>{setAsset(a);setVoice(v);}).catch(caught=>setError(caught instanceof Error?caught.message:'Could not load integration status'));},[]);
  return <section className="catalog-page"><div className="page-heading"><span className="eyebrow">Experiences</span><h1>Voice, 360, and AR</h1></div>{error?<ErrorState message={error}/>:!asset||!voice?<LoadingState text="Loading integrations..."/>:<div className="metric-grid"><article><span>Voice</span><strong>{String(voice.status)}</strong><p>Provider: {String(voice.provider)}</p></article><article><span>360 / AR</span><strong>{String(asset.status)}</strong><p>{String(asset.reason)}</p></article><article><span>Widget</span><strong>Available</strong><Link className="button secondary" to="/ai-assistant">Open assistant</Link></article></div>}</section>;
}

function DealerInventoryPage(){
  const [form,setForm]=useState({title:'',brand:'',modelName:'',variantName:'',city:'',manufactureYear:'2025',kilometers:'0',fuelType:'',transmission:'',owners:'1',price:'',description:''});
  const [listingId,setListingId]=useState('');
  const [error,setError]=useState('');const [success,setSuccess]=useState('');
  const [catalogError,setCatalogError]=useState('');
  const [brands,setBrands]=useState<Array<{id:number;name:string;slug:string}>>([]);
  const [models,setModels]=useState<Array<Record<string,unknown>>>([]);
  const [variants,setVariants]=useState<CatalogVariant[]>([]);
  const [brandId,setBrandId]=useState('');
  const [modelSlug,setModelSlug]=useState('');
  const [variantId,setVariantId]=useState('');
  useEffect(()=>{
    marketplaceApi.brands().then(setBrands).catch(caught=>setCatalogError(caught instanceof Error?caught.message:'Could not load makes'));
  },[]);
  useEffect(()=>{
    if(!brandId)return;
    let active=true;
    marketplaceApi.models(brandId,undefined,500)
      .then(result=>{if(active)setModels(result.content);})
      .catch(caught=>{if(active)setCatalogError(caught instanceof Error?caught.message:'Could not load models');});
    return ()=>{active=false;};
  },[brandId]);
  useEffect(()=>{
    if(!modelSlug)return;
    let active=true;
    marketplaceApi.modelVariants(modelSlug)
      .then(result=>{
        if(!active)return;
        setVariants(result);
        setForm(current=>({...current,variantName:'',fuelType:result[0]?.fuelType??'',transmission:result[0]?.transmission??''}));
      })
      .catch(caught=>{if(active)setCatalogError(caught instanceof Error?caught.message:'Could not load variants');});
    return ()=>{active=false;};
  },[modelSlug]);
  async function submit(event:FormEvent){event.preventDefault();setError('');setSuccess('');
    if(!form.title.trim()||!form.brand.trim()||!form.modelName.trim()||!form.city.trim()||!form.price){setError('Title, brand, model, city, and price are required');return;}
    try{
      const data={...form,manufactureYear:Number(form.manufactureYear),kilometers:Number(form.kilometers),owners:Number(form.owners),price:Number(form.price)};
      if(listingId){await marketplaceApi.updateUsedCar(Number(listingId),data);}else{await marketplaceApi.createUsedCar(data);}
      setSuccess(listingId?'Used-car listing updated.':'Used-car listing published.');
    }catch(caught){setError(caught instanceof Error?caught.message:'Could not save listing');}
  }
  const fuelOptions=Array.from(new Set(variants.map(variant=>variant.fuelType))).sort();
  const transmissionOptions=Array.from(new Set(variants.filter(variant=>!form.fuelType||variant.fuelType===form.fuelType).map(variant=>variant.transmission))).sort();
  const availableVariants=variants.filter(variant=>
    (!form.fuelType||variant.fuelType===form.fuelType)&&
    (!form.transmission||variant.transmission===form.transmission));
  function changeBrand(nextId:string){
    const selected=brands.find(brand=>String(brand.id)===nextId);
    setBrandId(nextId);setModelSlug('');setVariantId('');setModels([]);setVariants([]);
    setForm(current=>({...current,brand:selected?.name??'',modelName:'',variantName:'',fuelType:'',transmission:''}));
  }
  function changeModel(nextSlug:string){
    const selected=models.find(model=>String(model.slug)===nextSlug);
    setModelSlug(nextSlug);setVariantId('');setVariants([]);
    setForm(current=>({...current,modelName:String(selected?.name??''),variantName:'',fuelType:'',transmission:''}));
  }
  function changeFuel(nextFuel:string){
    setVariantId('');
    setForm(current=>{
      const transmissionsForFuel=variants.filter(variant=>variant.fuelType===nextFuel);
      const nextTransmission=transmissionsForFuel.some(variant=>variant.transmission===current.transmission)
        ?current.transmission:transmissionsForFuel[0]?.transmission??'';
      return {...current,fuelType:nextFuel,transmission:nextTransmission,variantName:''};
    });
  }
  function changeVariant(nextId:string){
    const selected=variants.find(variant=>String(variant.id)===nextId);
    setVariantId(nextId);
    if(selected)setForm(current=>({...current,variantName:selected.name,fuelType:selected.fuelType,transmission:selected.transmission}));
    else setForm(current=>({...current,variantName:''}));
  }
  return <section className="catalog-page"><div className="page-heading"><span className="eyebrow">Dealer inventory</span><h1>Add or update a used car</h1></div><form className="auth-card wide-form" onSubmit={submit}>{error&&<ErrorState message={error}/>} {catalogError&&<ErrorState message={catalogError}/>} {success&&<div className="state-card"><strong>{success}</strong></div>}
    <label>Listing ID for update<input value={listingId} onChange={e=>setListingId(e.target.value)} /></label>
    <div className="form-grid"><label>Title<input value={form.title} onChange={e=>setForm({...form,title:e.target.value})}/></label><label>Make<select required value={brandId} onChange={e=>changeBrand(e.target.value)}><option value="">Select make</option>{brands.map(brand=><option key={brand.id} value={brand.id}>{brand.name}</option>)}</select></label><label>Model<select required value={modelSlug} disabled={!brandId} onChange={e=>changeModel(e.target.value)}><option value="">Select model</option>{models.map(model=><option key={String(model.id)} value={String(model.slug)}>{String(model.name)}</option>)}</select></label><label>Variant<select value={variantId} disabled={!modelSlug||variants.length===0} onChange={e=>changeVariant(e.target.value)}><option value="">Select variant</option>{availableVariants.map(variant=><option key={variant.id} value={variant.id}>{variant.name}</option>)}</select></label><label>City<input value={form.city} onChange={e=>setForm({...form,city:e.target.value})}/></label><label>Manufacture year<input type="number" value={form.manufactureYear} onChange={e=>setForm({...form,manufactureYear:e.target.value})}/></label><label>Kilometers<input type="number" value={form.kilometers} onChange={e=>setForm({...form,kilometers:e.target.value})}/></label><label>Price ₹<input type="number" value={form.price} onChange={e=>setForm({...form,price:e.target.value})}/></label><label>Fuel<select value={form.fuelType} disabled={!modelSlug||fuelOptions.length===0} onChange={e=>changeFuel(e.target.value)}><option value="">Select fuel</option>{fuelOptions.map(fuel=><option key={fuel}>{fuel}</option>)}</select></label><label>Transmission<select value={form.transmission} disabled={!modelSlug||transmissionOptions.length===0} onChange={e=>{setVariantId('');setForm(current=>({...current,transmission:e.target.value,variantName:''}));}}><option value="">Select transmission</option>{transmissionOptions.map(transmission=><option key={transmission}>{transmission}</option>)}</select></label><label>Owners<input type="number" value={form.owners} onChange={e=>setForm({...form,owners:e.target.value})}/></label></div><label>Description<textarea value={form.description} onChange={e=>setForm({...form,description:e.target.value})}/></label><button className="button primary" type="submit">{listingId?'Update listing':'Publish listing'}</button></form></section>;
}

function WidgetsPage(){
  const [name,setName]=useState('Car search widget');const [theme,setTheme]=useState('light');
  const [embedCode,setEmbedCode]=useState('');const [error,setError]=useState('');
  async function submit(event:FormEvent){event.preventDefault();setError('');try{const result=await marketplaceApi.createWidget({name,theme});setEmbedCode(String(result.embedCode));}catch(caught){setError(caught instanceof Error?caught.message:'Could not create widget');}}
  return <section className="catalog-page"><div className="page-heading"><span className="eyebrow">Website tools</span><h1>Widget configuration</h1></div><form className="auth-card" onSubmit={submit}>{error&&<ErrorState message={error}/>}<label>Widget name<input value={name} onChange={e=>setName(e.target.value)}/></label><label>Theme<select value={theme} onChange={e=>setTheme(e.target.value)}><option value="light">Light</option><option value="dark">Dark</option></select></label><button className="button primary" type="submit">Generate embed code</button>{embedCode&&<label>Embed code<textarea value={embedCode} readOnly/></label>}</form></section>;
}

export default function App() {
  return (
    <Layout>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/new-cars" element={<NewCarsPage />} />
        <Route path="/new-cars/:brand/:model" element={<NewCarDetailPage />} />
        <Route path="/new-cars/:slug" element={<NewCarDetailPage />} />
        <Route path="/used-cars" element={<UsedCarsPage />} />
        <Route path="/used-cars/:slug" element={<UsedCarDetailPage />} />
        <Route path="/compare" element={<ComparePage />} />
        <Route path="/emi-calculator" element={<EmiPage />} />
        <Route path="/enquiry" element={<LeadPage />} />
        <Route path="/dealer/plans" element={<PlansPage />} />
        <Route path="/ai-assistant" element={<AiPage />} />
        <Route path="/experiences" element={<AssetsPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/dealer/register" element={<DealerRegisterPage />} />
        <Route element={<ProtectedRoute />}>
          <Route path="/profile" element={<ProfilePage />} />
        </Route>
        <Route element={<ProtectedRoute roles={['DEALER', 'ADMIN']} />}>
          <Route path="/dealer/dashboard" element={<DealerDashboardPage />} />
          <Route path="/dealer/inventory" element={<DealerInventoryPage />} />
          <Route path="/dealer/widgets" element={<WidgetsPage />} />
          <Route path="/dealer/leads" element={<DealerLeadsPage />} />
          <Route path="/dealer/test-drives" element={<DealerTestDrivesPage />} />
          <Route path="/dealer/bookings" element={<DealerBookingsPage />} />
          <Route path="/dealer/subscription" element={<SubscriptionPage />} />
        </Route>
        <Route element={<ProtectedRoute roles={['ADMIN']} />}>
          <Route path="/admin" element={<AdminPage />} />
          <Route path="/admin/leads" element={<AdminLeadsPage />} />
          <Route path="/admin/payments" element={<AdminPaymentsPage />} />
          <Route path="/admin/audit" element={<AdminAuditPage />} />
        </Route>
        <Route path="/403" element={<AccessDeniedPage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </Layout>
  );
}
