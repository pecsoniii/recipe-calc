package com.recipescaler.di

import android.content.Context
import com.recipescaler.data.datastore.SettingsDataStore
import com.recipescaler.data.db.AppDatabase
import com.recipescaler.data.db.dao.IngredientDao
import com.recipescaler.data.db.dao.RecipeDao
import com.recipescaler.data.repository.BillingRepository
import com.recipescaler.data.repository.RecipeRepository
import com.recipescaler.domain.usecase.*
import com.recipescaler.util.AnalyticsManager
import com.recipescaler.util.BillingManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    fun provideRecipeDao(database: AppDatabase): RecipeDao {
        return database.recipeDao()
    }

    @Provides
    fun provideIngredientDao(database: AppDatabase): IngredientDao {
        return database.ingredientDao()
    }

    @Provides
    @Singleton
    fun provideRecipeRepository(recipeDao: RecipeDao, ingredientDao: IngredientDao): RecipeRepository {
        return RecipeRepository(recipeDao, ingredientDao)
    }

    @Provides
    @Singleton
    fun provideSettingsDataStore(@ApplicationContext context: Context): SettingsDataStore {
        return SettingsDataStore(context)
    }

    @Provides
    @Singleton
    fun provideBillingManager(
        @ApplicationContext context: Context,
        settingsDataStore: SettingsDataStore,
        applicationScope: CoroutineScope
    ): BillingManager {
        return BillingManager(context, settingsDataStore, applicationScope)
    }

    @Provides
    @Singleton
    fun provideBillingRepository(billingManager: BillingManager): BillingRepository {
        return BillingRepository(billingManager)
    }

    @Provides
    @Singleton
    fun provideAnalyticsManager(@ApplicationContext context: Context): AnalyticsManager {
        return AnalyticsManager(context)
    }

    @Provides
    fun provideSaveRecipeUseCase(repository: RecipeRepository): SaveRecipeUseCase {
        return SaveRecipeUseCase(repository)
    }

    @Provides
    fun provideGetRecipesUseCase(repository: RecipeRepository): GetRecipesUseCase {
        return GetRecipesUseCase(repository)
    }

    @Provides
    fun provideScaleRecipeUseCase(): ScaleRecipeUseCase {
        return ScaleRecipeUseCase()
    }

    @Provides
    fun provideGenerateGroceryListUseCase(scaleRecipeUseCase: ScaleRecipeUseCase): GenerateGroceryListUseCase {
        return GenerateGroceryListUseCase(scaleRecipeUseCase)
    }

    @Provides
    fun provideConvertUnitsUseCase(): ConvertUnitsUseCase {
        return ConvertUnitsUseCase()
    }
}