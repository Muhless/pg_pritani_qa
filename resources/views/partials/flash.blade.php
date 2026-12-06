{{-- Flash message --}}
@if (session('success'))
    <div role="status" class="mb-4 px-4 py-3 rounded-md bg-paddy-soft text-paddy-dark text-sm">
        {{ session('success') }}
    </div>
@endif
@if (session('warning'))
    <div role="alert" class="mb-4 px-4 py-3 rounded-md bg-wheat/20 text-ink text-sm">
        {{ session('warning') }}
    </div>
@endif
@if (session('error'))
    <div role="alert" class="mb-4 px-4 py-3 rounded-md bg-clay/10 text-clay text-sm">
        {{ session('error') }}
    </div>
@endif

@if (session('success'))
    @push('scripts')
        <script>
            Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'success',
                title: @json(session('success')),
                showConfirmButton: false,
                timer: 3000,
                timerProgressBar: true,
            });
        </script>
    @endpush
@endif
