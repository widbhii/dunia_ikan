<?php

namespace Tests\Feature;

use App\Models\Address;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class AddressManagementTest extends TestCase
{
    use RefreshDatabase;

    private function makeAddress(User $user, bool $primary = false): Address
    {
        return Address::create([
            'user_id' => $user->id,
            'recipient_name' => 'Pemilik Akuarium',
            'phone' => '081234567890',
            'city' => 'Bandung',
            'province' => 'Jawa Barat',
            'postal_code' => '40123',
            'full_address' => 'Jl. Ikan Hias No. 10',
            'is_primary' => $primary,
        ]);
    }

    public function test_deleting_primary_address_promotes_another_saved_address(): void
    {
        $user = User::factory()->create(['role' => 'buyer']);
        $primary = $this->makeAddress($user, true);
        $replacement = $this->makeAddress($user);

        $this->actingAs($user)->delete('/addresses/'.$primary->id)->assertRedirect();

        $this->assertDatabaseMissing('addresses', ['id' => $primary->id]);
        $this->assertDatabaseHas('addresses', [
            'id' => $replacement->id,
            'is_primary' => true,
        ]);
    }

    public function test_primary_address_cannot_be_unset_when_it_is_the_only_address(): void
    {
        $user = User::factory()->create(['role' => 'buyer']);
        $address = $this->makeAddress($user, true);

        $this->actingAs($user)->put('/addresses/'.$address->id, [
            'recipient_name' => $address->recipient_name,
            'phone' => $address->phone,
            'city' => $address->city,
            'province' => $address->province,
            'postal_code' => $address->postal_code,
            'full_address' => $address->full_address,
            'is_primary' => false,
        ])->assertRedirect();

        $this->assertDatabaseHas('addresses', [
            'id' => $address->id,
            'is_primary' => true,
        ]);
    }

    public function test_unsetting_primary_address_promotes_the_most_recent_other_address(): void
    {
        $user = User::factory()->create(['role' => 'buyer']);
        $primary = $this->makeAddress($user, true);
        $replacement = $this->makeAddress($user);

        $this->actingAs($user)->put('/addresses/'.$primary->id, [
            'recipient_name' => $primary->recipient_name,
            'phone' => $primary->phone,
            'city' => $primary->city,
            'province' => $primary->province,
            'postal_code' => $primary->postal_code,
            'full_address' => $primary->full_address,
            'is_primary' => false,
        ])->assertRedirect();

        $this->assertDatabaseHas('addresses', ['id' => $replacement->id, 'is_primary' => true]);
        $this->assertDatabaseHas('addresses', ['id' => $primary->id, 'is_primary' => false]);
    }
}
